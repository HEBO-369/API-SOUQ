package com.apisouq.backend.features.seller.validation;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;

public class BaseUrlValidator {
 private  final    DnsResolver dnsResolver;
 private  final ErrorCollector errorCollector;
 private          URI uri;

    public BaseUrlValidator  (DnsResolver dnsResolver, ErrorCollector errorCollector){
        this.dnsResolver=dnsResolver;
        this.errorCollector=errorCollector;
    }

    public boolean isValid(String baseURL){
        if(!validateStructureBaseURL(baseURL)){
            return false;
        }
        if(!validateIPOfBaseURL(uri.getHost())){
            return  false;
        }
        return  true;
    }

public boolean validateStructureBaseURL(String baseURL ){
        try{
         this.uri=new URI(baseURL);

        } catch (URISyntaxException e) {
errorCollector.add("External_BaseURl", "INVALID_BASE_URL","not valid base url");
return false;

        }
//https
        if(!"https".equalsIgnoreCase(uri.getScheme())){
            errorCollector.add("External_BaseURl", "INVALID_BASE_URL_NOT_HTTPS","no https");
            return false;
        }
        if(uri.getHost()==null || uri.getHost().isBlank()||ValidationConstants.NOT_ALLOWED_LOCAL_HOST.contains( uri.getHost()) ){
            errorCollector.add("External_BaseURl", "NOT_VALID_HOSTNAME_INVALID_BASE","not valid hosted name");
            return false;
        }
        if(uri.getUserInfo()!=null){
            errorCollector.add("External_BaseURl", "INVALID_BASE_NO_ACCEPTED_USERINFO","not accepted userinfo name");
            return false;
        }
    if (uri.getQuery() != null) {
        errorCollector.add(
                "externalBaseUrl",
                "URL_CONTAINS_QUERY",
                "URL must not contain query parameters"
        );
        return false;
    }

    if (uri.getFragment() != null) {
        errorCollector.add(
                "externalBaseUrl",
                "URL_CONTAINS_FRAGMENT",
                "URL must not contain fragments"
        );
        return false;
    }

return  true;

}

public  boolean validateIPOfBaseURL(String host) {
    InetAddress[] addresses;
    try {
        addresses = dnsResolver.resolve(host);

    } catch (UnknownHostException e) {
        errorCollector.add(
                "externalBaseUrl",
                "DNS_RESOLUTION_FAILED",
                "Unable to resolve hostname"
        );
        return false;
    }
    if (addresses == null || addresses.length == 0) {
        errorCollector.add(
                "externalBaseUrl",
                "DNS_RESOLUTION_FAILED",
                "Hostname resolved to no IP addresses"
        );
        return false;
    }


        for (InetAddress address : addresses) {

            if (address == null || isUnsafeIP(address)) {
                errorCollector.add(
                        "externalBaseUrl",
                        "UNSAFE_IP_ADDRESS",
                        "Hostname resolves to an unsafe IP address"
                );

                return false;
            }
        }
        return true;
    }




private boolean isUnsafeIP(InetAddress address){
    return address.isAnyLocalAddress()
//            || address.isLoopbackAddress()// mean localhost address
            || address.isLinkLocalAddress()
            || address.isSiteLocalAddress()
            || address.isMulticastAddress();
}










    public static void main(String[] args) {

        InetAddress address ;
try {
    address  = InetAddress.getByName("127.0.0.1");

} catch (UnknownHostException e) {
    throw new RuntimeException(e);
}

        System.out.println(address.isLoopbackAddress());
        System.out.println(address.isSiteLocalAddress());
        System.out.println(address.isLinkLocalAddress());
        System.out.println(address.isAnyLocalAddress());
        System.out.println(address.isMulticastAddress());
    }
}
