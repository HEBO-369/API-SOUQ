package com.apisouq.backend.features.seller.service;

public class PathNormalizer {
    private PathNormalizer(){}

    public  static String normalize(String path){
        if(path==null  ||path.isBlank() ){
            return  "/";
        }
        String p=path.trim();

        if(!p.startsWith("/")){
            p="/"+p;
        }
        String[] segments=p.split("/");
        StringBuilder normalized=new StringBuilder();
        for(String segment:segments){
            if(segment.isEmpty()) continue;

            if(normalized.length()>0){
                normalized.append("/");
            }
            normalized.append(normalizeSegment(segment));

        }
        return  normalized.isEmpty()?"/":normalized.toString().toLowerCase();


    }

    private  static String normalizeSegment(String seg){
        if(seg.startsWith("{") && seg.endsWith("}")  )return "{param}"; //   product/{id}
        if(seg.startsWith(":"))return  "{param}";  //    product/:
    if(seg.matches("\\d+")) return  "{param}"; //     product/52        //there was error here
return  seg;
    }

}
