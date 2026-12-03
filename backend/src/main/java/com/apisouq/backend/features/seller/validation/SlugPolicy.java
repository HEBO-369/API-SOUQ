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
    public void validate(String slug){
ErrorCollector errors=new ErrorCollector();
if(slug == null||slug.isEmpty() || slug.isBlank() ){
    errors.add("slug","SLUG_IS_REQUIRED", "slug is required can not be null or empty or blank");
    return ;
}
if(!checkMaxsize(slug.length())){
    errors.add("slug", "SLUG_SIZE_More_THAN_MIN","slug is more than max");
    return;
}
if(!checkMinSize(slug.length())){
            errors.add("slug", "SLUG_SIZE_LESS_THAN_MIN","slug is  less than min");
            return;
        }
if(isReversed(slug)){
    errors.add("slug", "SLUG_WORD_IS_REVERSED","slug word is reversed");
}
if(!isValidSlug(slug)){
    errors.add("slug", "SLUG_STRUCTURE_ISINVALID","slug has invalid structure");

}




    }
    private  boolean checkMinSize(int sz){
        return  sz>=ValidationConstants.MIN_SLUG_LENGTH;
    }
    private boolean checkMaxsize(int sz){
      return   sz<=ValidationConstants.MAX_SLUG_LENGTH;
    }
private  boolean isReversed(String slug){
        return  ValidationConstants.RESERVED_SLUGS.contains(slug);
}
    private static boolean isValidSlug(String slug) {
        return slug.matches(ValidationConstants.SLUG_REGEX);
    }

}
