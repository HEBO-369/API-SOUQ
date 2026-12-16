package com.apisouq.backend.features.seller.validation;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class SystemDnsResolver implements   DnsResolver{

    @Override
    public InetAddress[] resolve(String host) throws UnknownHostException {
        return InetAddress.getAllByName(host);
    }
}
