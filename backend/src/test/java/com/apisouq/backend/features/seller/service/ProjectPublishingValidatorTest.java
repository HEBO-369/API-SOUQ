//package com.apisouq.backend.features.seller.service;
//
//import com.apisouq.backend.features.seller.validation.BaseUrlValidator;
//import com.apisouq.backend.features.seller.validation.ErrorCollector;
//import org.junit.jupiter.params.ParameterizedTest;
//import org.junit.jupiter.params.provider.ValueSource;
//
//import java.net.InetAddress;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//class ProjectPublishingValidatorTest {
//    @ParameterizedTest
//    @ValueSource(strings = {"", "invalid", "http://example.org", "https://user:pass@example.org",
//            "https://example.org?token=x", "https://example.org#fragment", "https://localhost"})
//    void invalidUrlsDoNotReachDns(String url) {
//        var errors = new ErrorCollector();
//        var validator = new BaseUrlValidator(host -> { throw new AssertionError(); }, errors);
//        assertThat(validator.isValid(url)).isFalse();
//        assertThat(errors.hasErrors()).isTrue();
//    }
//
//    @ParameterizedTest
//    @ValueSource(strings = {"127.0.0.1", "::1", "fd00::1", "10.1.2.3", "169.254.169.254", "100.64.1.1"})
//    void rejectsMixedDnsAnswers(String address) {
//        var validator = new BaseUrlValidator(host -> new InetAddress[]{
//                InetAddress.getByName("8.8.8.8"), InetAddress.getByName(address)}, new ErrorCollector());
//        assertThat(validator.isValid("https://provider.test")).isFalse();
//    }
//}
