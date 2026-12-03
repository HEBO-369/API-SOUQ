/*
check exception mean must put try/catch
 */
package com.apisouq.backend.features.seller.validation;


public class SlugPolicy {
    public static String generate(String title) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        return title.trim()
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
    public static boolean validate(String slug){
ErrorCollector errors=new ErrorCollector();
if(slug == null||slug.isEmpty() || slug.isBlank() ){
    errors.add("slug","SLUG_IS_REQUIRED", "slug is required can not be null or empty or blank");
    return false;
}
if(!checkMaxsize(slug.length())){
    errors.add("slug", "SLUG_SIZE_More_THAN_MIN","slug is more than max");
    return false;
}
if(!checkMinSize(slug.length())){
            errors.add("slug", "SLUG_SIZE_LESS_THAN_MIN","slug is  less than min");
    return false;
}
if(isReversed(slug)){
    errors.add("slug", "SLUG_WORD_IS_REVERSED","slug word is reversed");
    return false;
}
if(!isValidSlug(slug)){
    errors.add("slug", "SLUG_STRUCTURE_ISINVALID","slug has invalid structure");
    return false;
}


return true;


    }
    private static boolean checkMinSize(int sz){
        return  sz>=ValidationConstants.MIN_SLUG_LENGTH;
    }
    private static boolean checkMaxsize(int sz){
      return   sz<=ValidationConstants.MAX_SLUG_LENGTH;
    }
private static boolean isReversed(String slug){
        return  ValidationConstants.RESERVED_SLUGS.contains(slug);
}
    private static boolean isValidSlug(String slug) {
        return slug.matches(ValidationConstants.SLUG_REGEX);
    }

}
