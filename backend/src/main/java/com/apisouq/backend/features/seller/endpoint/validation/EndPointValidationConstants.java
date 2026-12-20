package com.apisouq.backend.features.seller.endpoint.validation;

import java.util.Set;

public class EndPointValidationConstants {

   public   static final Set<String> ALLOWED_TYPES=Set.of(
           "string",
           "integer",
           "number",
           "boolean"

   );
   public  static  final Set<String>RESERVED_HEADERS=Set.of(
           "host",
           "authorization",
           "content-length",
           "x-api-key",
           "x-gateway-secret"
   );

   public static final Set<String> ALLOWED_KEYWORDS = Set.of(
           "type",
           "properties",
           "required",
           "items",
           "enum",
           "description",
           "format"
   );
   public static final Set<String> ALLOWED_SCHEMA_TYPES = Set.of(
           "object",
           "array",
           "string",
           "integer",
           "number",
           "boolean"
   );

   public static final int MAX_SCHEMA_SIZE = 50 * 1024;
   public static final int MAX_DEPTH = 6;


   public static final Set<String> ALLOWED_FORMATS = Set.of(
           "date-time",
           "date",
           "email",
           "uuid"
   );

   public static final Set<String> TEXT_CONTENT_TYPES = Set.of(
           "text/plain",
           "text/html",
           "text/csv",
           "application/xml",
           "text/xml"
   );

   public static final int MAX_EXAMPLE_SIZE = 50 * 1024;
   public static final int MAX_TOTAL_EXAMPLES_SIZE = 200 * 1024;


}
