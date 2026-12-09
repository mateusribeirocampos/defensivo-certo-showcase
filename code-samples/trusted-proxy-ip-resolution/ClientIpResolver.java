package com.example.api.common;

// NOTE FOR THIS SHOWCASE: class name, package, header names, and topology
// details have been generalized. The resolution algorithm and the security
// reasoning in the comments are real. This excerpt also depends on a small
// `Cidr` helper (CIDR parsing + IP validation) not included here for brevity.

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Resolves the real client IP behind one or more proxies, for use as a
 * rate-limit key. The mechanism is pure: only the deployment's own
 * configuration decides which proxies are trusted. An empty list (the
 * default) trusts nobody, so {@code getRemoteAddr()} always wins even if
 * an {@code X-Forwarded-For} header is present.
 *
 * <p>Why not trust {@code X-Forwarded-For} directly: any client can send
 * that header with any value. Without first verifying that the immediate
 * TCP peer is a proxy this deployment actually trusts, an attacker can
 * simply choose their own rate-limit key.
 *
 * <p>Algorithm: (1) the immediate TCP peer ({@code getRemoteAddr()}) must
 * be on the trusted list, or the whole header is ignored; (2) once
 * trusted, walk {@code X-Forwarded-For} from RIGHT to LEFT, peeling off
 * entries that are themselves trusted proxies (multi-hop chains); the
 * first untrusted entry is the real client. If every entry is trusted (no
 * client left) or the header is absent, fall back to
 * {@code getRemoteAddr()}.
 */
@Component
public class ClientIpResolver {

	private static final String HEADER = "X-Forwarded-For";

	/** Headers for the internal gateway-assertion contract, see below. */
	static final String HEADER_ASSERTED_CLIENT_IP = "X-Asserted-Client-Ip";
	static final String HEADER_GATEWAY_TOKEN = "X-Gateway-Token";

	private final List<Cidr> trusted;

	private final String gatewaySharedSecret;

	public ClientIpResolver(
			@Value("${app.security.trusted-proxies:}") List<String> trustedProxies,
			@Value("${app.security.gateway-shared-secret:}") String gatewaySharedSecret) {
		this.trusted = trustedProxies.stream()
				.filter(s -> !s.isBlank())
				.map(Cidr::parse)
				.toList();
		this.gatewaySharedSecret = gatewaySharedSecret == null ? "" : gatewaySharedSecret.trim();
	}

	public String resolve(HttpServletRequest request) {
		String assertedByGateway = ipAssertedByGateway(request);
		if (assertedByGateway != null) {
			return assertedByGateway;
		}

		String immediatePeer = request.getRemoteAddr();
		if (!isTrusted(immediatePeer)) {
			return immediatePeer;
		}

		String header = request.getHeader(HEADER);
		if (header == null || header.isBlank()) {
			return immediatePeer;
		}

		String[] chain = header.split(",");
		for (int i = chain.length - 1; i >= 0; i--) {
			String candidate = chain[i].trim();
			if (candidate.isEmpty()) {
				continue; // stray comma carries no information, skip it
			}
			if (isTrusted(candidate)) {
				continue; // trusted hop: peel it off and keep going left
			}
			// First untrusted entry = the real client, but only if it's a
			// valid IP. A forged or malformed value must not become the
			// rate-limit key; the trusted peer (always a valid container IP)
			// is the safe fallback, and we stop walking left (entries further
			// left are more attacker-controllable).
			return Cidr.isValidIp(candidate) ? candidate : immediatePeer;
		}
		// Chain had only empty or trusted entries: no client left over.
		return immediatePeer;
	}

	private boolean isTrusted(String ip) {
		return trusted.stream().anyMatch(cidr -> cidr.contains(ip));
	}

	/**
	 * The IP an upstream gateway asserts, once it proves it really is that
	 * gateway, or {@code null}, falling back to chain resolution.
	 *
	 * <p>This exists for topologies where the chain-walking heuristic above
	 * can't reach the real client because of how many hops or how much
	 * shared infrastructure sits in front of the request. Trusting an
	 * address range for that shared infrastructure isn't safe: it's
	 * multi-tenant, so any other tenant of the same platform could forge
	 * the chain and choose their own key too. Instead, trust is placed in
	 * whoever can PROVE they are the gateway, via a shared secret, which
	 * survives region, provider, and CDN changes that would break an
	 * address-range assumption.
	 *
	 * <p>Fails safe in three places: an unset secret disables the whole
	 * mechanism; a non-matching token causes the header to be ignored
	 * entirely; and the asserted value still has to be a syntactically
	 * valid IP, so a leaked secret or a buggy gateway can't turn the
	 * rate-limit key into arbitrary text.
	 *
	 * <p>Compared with {@link MessageDigest#isEqual} so the secret can't
	 * leak through response-timing differences.
	 */
	private String ipAssertedByGateway(HttpServletRequest request) {
		if (!gatewayAuthenticated(request)) {
			return null;
		}
		String asserted = request.getHeader(HEADER_ASSERTED_CLIENT_IP);
		if (asserted == null || asserted.isBlank()) {
			return null;
		}
		return Cidr.isValidIp(asserted.trim()) ? asserted.trim() : null;
	}

	/**
	 * Whether the caller proved it is the trusted gateway. Returns a
	 * boolean only, never the secret or a hint about it. Constant-time
	 * comparison.
	 */
	public boolean gatewayAuthenticated(HttpServletRequest request) {
		if (gatewaySharedSecret.isEmpty()) {
			return false;
		}
		String presented = request.getHeader(HEADER_GATEWAY_TOKEN);
		return presented != null && MessageDigest.isEqual(
				presented.trim().getBytes(StandardCharsets.UTF_8),
				gatewaySharedSecret.getBytes(StandardCharsets.UTF_8));
	}
}
