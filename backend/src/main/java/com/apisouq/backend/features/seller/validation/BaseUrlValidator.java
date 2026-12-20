package com.apisouq.backend.features.seller.validation;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;

public class BaseUrlValidator {
    private final DnsResolver dnsResolver;
    private final ErrorCollector errors;

    public BaseUrlValidator(DnsResolver dnsResolver, ErrorCollector errors) {
        this.dnsResolver = dnsResolver;
        this.errors = errors;
    }

    public boolean isValid(String baseUrl) {
//        if (baseUrl == null || baseUrl.isBlank()) {
//            return invalid("BASE_URL_REQUIRED", "Enter an external HTTPS base URL in Hub Listing.");
//        }
//        URI uri;
//        try {
//            uri = new URI(baseUrl);
//        } catch (URISyntaxException ex) {
//            return invalid("INVALID_BASE_URL", "Enter a valid external HTTPS base URL.");
//        }
//        String host = uri.getHost();
//        if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null || host.equalsIgnoreCase("localhost")
//                || uri.getPort() == 0 || uri.getPort() > 65535) {
//            return invalid("INVALID_BASE_URL", "Use HTTPS and a public hostname with a valid port.");
//        }
//        if (uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
//            return invalid("INVALID_BASE_URL", "Remove credentials, query parameters and fragments from the URL.");
//        }
//        try {
//            InetAddress[] addresses = dnsResolver.resolve(host);
//            if (addresses == null || addresses.length == 0) {
//                return invalid("DNS_RESOLUTION_FAILED", "The base URL hostname has no IP addresses.");
//            }
//            for (InetAddress address : addresses) {
//                if (address == null || unsafe(address)) {
//                    return invalid("UNSAFE_IP_ADDRESS", "The base URL must resolve only to public addresses.");
//                }
//            }
//            return true;
//        } catch (UnknownHostException ex) {
//            return invalid("DNS_RESOLUTION_FAILED", "The base URL hostname could not be resolved.");
//        }
        return true ;
    }

    private boolean invalid(String code, String message) {
        errors.add("externalBaseUrl", code, message);
        return false;
    }

    private boolean unsafe(InetAddress address) {
        if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()
                || address.isSiteLocalAddress() || address.isMulticastAddress()) {
            return true;
        }
        byte[] bytes = address.getAddress();
        int first = Byte.toUnsignedInt(bytes[0]);
        int second = Byte.toUnsignedInt(bytes[1]);
        if (bytes.length == 16) {
            // Only global unicast IPv6 addresses, excluding documentation addresses.
            return (first & 0xe0) != 0x20
                    || (first == 0x20 && second == 1 && bytes[2] == 0x0d && bytes[3] == (byte) 0xb8);
        }
        int third = Byte.toUnsignedInt(bytes[2]);
        return first == 0 || first >= 240
                || (first == 100 && second >= 64 && second <= 127)
                || (first == 198 && (second == 18 || second == 19))
                || (first == 192 && second == 0 && (third == 0 || third == 2))
                || (first == 198 && second == 51 && third == 100)
                || (first == 203 && second == 0 && third == 113);
    }
}
