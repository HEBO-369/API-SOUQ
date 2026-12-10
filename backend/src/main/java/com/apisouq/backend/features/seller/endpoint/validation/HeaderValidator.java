package com.apisouq.backend.features.seller.endpoint.validation;

import com.apisouq.backend.features.seller.endpoint.dto.HeaderSpec;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import java.util.Locale;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class HeaderValidator {
    private static final Pattern HEADER_NAME_PATTERN =
            Pattern.compile("^[!#$%&'*+.^_`|~0-9A-Za-z-]+$");

private  final ErrorCollector errors;

public  HeaderValidator(ErrorCollector errors){
    this.errors=errors;
}
    public boolean validate(
            List<HeaderSpec> headers
    ) {
    boolean ok=true;


        if (headers == null) {
        return  true;
        }

        Set<String> usedNames = new HashSet<>();

        for (int i = 0; i < headers.size(); i++) {

            HeaderSpec header = headers.get(i);

            String field =   "[" + i + "]";

            if (header == null) {
                errors.add(
                        field,
                        "INVALID_HEADER",
                        "Header cannot be null"
                );
                ok=false;
                continue;
            }

            String name = header.getName();

            if (name == null || name.isBlank()) {

                errors.add(
                        field + ".name",
                        "INVALID_NAME",
                        "Header name cannot be empty"
                );
                ok=false;

                continue;
            }

            if (!HEADER_NAME_PATTERN.matcher(name).matches()) {

                errors.add(
                        field + ".name",
                        "INVALID_HEADER_NAME",
                        "Header name contains invalid characters"
                );
ok=false;
                continue;
            }

            String normalizedName = name.toLowerCase(Locale.ROOT);

            if (!usedNames.add(normalizedName)) {

                errors.add(
                        field + ".name",
                        "DUPLICATE_NAME",
                        "Header name already exists"
                );
                ok=false;

            }

            if (EndPointValidationConstants.RESERVED_HEADERS
                    .contains(normalizedName)) {

                errors.add(
                        field + ".name",
                        "RESERVED_HEADER",
                        "This header name is reserved by the platform"
                );
                ok=false;

            }
        }

        return ok;
    }
}
