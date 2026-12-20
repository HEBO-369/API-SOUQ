package com.apisouq.backend.features.seller.validation;

import java.net.InetAddress;
import java.net.UnknownHostException;

@org.springframework.stereotype.Component
public class SystemDnsResolver implements   DnsResolver{

    @Override
    public InetAddress[] resolve(String host) throws UnknownHostException {
        return InetAddress.getAllByName(host);
    }
}
