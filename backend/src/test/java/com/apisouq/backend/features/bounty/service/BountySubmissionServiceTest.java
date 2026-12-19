package com.apisouq.backend.features.bounty.service;

import com.apisouq.backend.common.exception.BountyConflictException;
import com.apisouq.backend.common.exception.BountyNotFoundException;
import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.features.adminreview.dto.AdminBountyDto;
import com.apisouq.backend.features.adminreview.dto.RejectBountyRequest;
import com.apisouq.backend.features.adminreview.service.AdminBountyReviewService;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.bounty.dto.BountyResponse;
import com.apisouq.backend.features.bounty.dto.BountySubmissionRequest;
import com.apisouq.backend.features.bounty.dto.BountySubmissionResponse;
import com.apisouq.backend.features.bounty.dto.MyBountyResponse;
import com.apisouq.backend.features.bounty.entity.BountyEntity;
import com.apisouq.backend.features.bounty.entity.BountySubmissionEntity;
import com.apisouq.backend.features.bounty.enums.BountyStatus;
import com.apisouq.backend.features.bounty.enums.BountySubmissionStatus;
import com.apisouq.backend.features.bounty.mapper.BountyMapper;
import com.apisouq.backend.features.bounty.repository.BountyRepository;
import com.apisouq.backend.features.bounty.repository.BountySubmissionRepository;
import com.apisouq.backend.features.buyer.entity.BuyerEntity;
import com.apisouq.backend.features.buyer.repository.BuyerRepository;
import com.apisouq.backend.features.checkout.config.PlatformProperties;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectStatus;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BountySubmissionServiceTest {

    @Mock
    private BountyRepository bountyRepository;

    @Mock
    private BountySubmissionRepository bountySubmissionRepository;

    @Mock
    private BuyerRepository buyerRepository;

    @Mock
    private ApiProjectRepository apiProjectRepository;

    @Mock
    private SellerRepository sellerRepository;

    private BountyService bountyService;
    private AdminBountyReviewService adminBountyReviewService;

    @BeforeEach
    void setUp() {
        bountyService = new BountyService(
                bountyRepository,
                bountySubmissionRepository,
                new BountyMapper(),
                buyerRepository,
                apiProjectRepository,
                sellerRepository,
                new PlatformProperties()
        );
        adminBountyReviewService = new AdminBountyReviewService(bountyRepository);
    }

    @Test
    void submitSolution_activeStatusString_succeedsAndSetsPendingTimestamps() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        ApiProjectEntity api = makeApi(50, 2, "seller_two", null, "ACTIVE");

        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(apiProjectRepository.findById(50)).thenReturn(Optional.of(api));
        when(bountySubmissionRepository.existsByBounty_IdAndSeller_UserIdAndApiProject_IdAndStatus(
                10, 2, 50, BountySubmissionStatus.PENDING)).thenReturn(false);
        when(bountySubmissionRepository.save(any(BountySubmissionEntity.class)))
                .thenAnswer(inv -> {
                    BountySubmissionEntity saved = inv.getArgument(0);
                    saved.setId(99);
                    return saved;
                });

        BountySubmissionResponse response = bountyService.submitSolution(
                10, 2, new BountySubmissionRequest(50, "  Rate limited & ready  ")
        );

        assertEquals(99, response.id());
        assertEquals(10, response.bountyId());
        assertEquals(2, response.sellerId());
        assertEquals("seller_two@example.com", response.sellerUsername());
        assertEquals(50, response.apiId());
        assertNotNull(response.api());
        assertEquals("Weather API", response.api().title());
        assertEquals("Rate limited & ready", response.codePayload());
        assertEquals(BountySubmissionStatus.PENDING, response.status());
        assertNotNull(response.submissionDate());
        assertNotNull(response.updatedAt());
    }

    @Test
    void submitSolution_publishedStateAndBlankNotes_succeedsWithNullNotes() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        ApiProjectEntity api = makeApi(50, 2, "seller_two", ApiProjectStatus.PUBLISHED, null);

        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(apiProjectRepository.findById(50)).thenReturn(Optional.of(api));
        when(bountySubmissionRepository.existsByBounty_IdAndSeller_UserIdAndApiProject_IdAndStatus(
                10, 2, 50, BountySubmissionStatus.PENDING)).thenReturn(false);
        when(bountySubmissionRepository.save(any(BountySubmissionEntity.class)))
                .thenAnswer(inv -> {
                    BountySubmissionEntity saved = inv.getArgument(0);
                    saved.setId(100);
                    return saved;
                });

        BountySubmissionResponse response = bountyService.submitSolution(
                10, 2, new BountySubmissionRequest(50, "   ")
        );

        assertNull(response.codePayload());
        assertEquals("PUBLISHED", response.api().status());
        assertEquals(BountySubmissionStatus.PENDING, response.status());
    }

    @ParameterizedTest
    @EnumSource(value = BountyStatus.class, names = {"FULFILLED", "CLOSED", "PENDING", "REJECTED"})
    void submitSolution_closedOrUnopenBounty_throwsConflict(BountyStatus status) {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", status);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));

        assertThrows(BountyConflictException.class,
                () -> bountyService.submitSolution(10, 2, new BountySubmissionRequest(50, null)));
        verify(bountySubmissionRepository, never()).save(any());
    }

    @Test
    void submitSolution_ownBounty_throwsAccessDenied() {
        BountyEntity bounty = makeBounty(10, 2, "dual_user", BountyStatus.OPEN);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));

        assertThrows(AccessDeniedException.class,
                () -> bountyService.submitSolution(10, 2, new BountySubmissionRequest(50, null)));
        verify(apiProjectRepository, never()).findById(any());
    }

    @Test
    void submitSolution_apiOwnedByAnotherSeller_throwsAccessDenied() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        ApiProjectEntity api = makeApi(50, 99, "other_seller", ApiProjectStatus.PUBLISHED, "ACTIVE");

        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(apiProjectRepository.findById(50)).thenReturn(Optional.of(api));

        assertThrows(AccessDeniedException.class,
                () -> bountyService.submitSolution(10, 2, new BountySubmissionRequest(50, null)));
    }

    @ParameterizedTest
    @EnumSource(value = ApiProjectStatus.class, names = {"DRAFT", "PENDING_REVIEW", "REJECTED", "ARCHIVED"})
    void submitSolution_inactiveApi_throwsIllegalArgument(ApiProjectStatus projectStatus) {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        ApiProjectEntity api = makeApi(50, 2, "seller_two", projectStatus, null);

        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(apiProjectRepository.findById(50)).thenReturn(Optional.of(api));

        assertThrows(IllegalArgumentException.class,
                () -> bountyService.submitSolution(10, 2, new BountySubmissionRequest(50, null)));
    }

    @Test
    void submitSolution_duplicatePendingSameApi_throwsConflict() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        ApiProjectEntity api = makeApi(50, 2, "seller_two", ApiProjectStatus.PUBLISHED, "ACTIVE");

        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(apiProjectRepository.findById(50)).thenReturn(Optional.of(api));
        when(bountySubmissionRepository.existsByBounty_IdAndSeller_UserIdAndApiProject_IdAndStatus(
                10, 2, 50, BountySubmissionStatus.PENDING)).thenReturn(true);

        assertThrows(BountyConflictException.class,
                () -> bountyService.submitSolution(10, 2, new BountySubmissionRequest(50, "retry")));
        verify(bountySubmissionRepository, never()).save(any());
    }

    @Test
    void getBountySubmissions_ownerSeesAll_sellerSeesOnlyOwn() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        ApiProjectEntity api = makeApi(50, 2, "seller_two", ApiProjectStatus.PUBLISHED, "ACTIVE");
        BountySubmissionEntity sub = BountySubmissionEntity.builder()
                .id(7)
                .bounty(bounty)
                .seller(api.getSeller())
                .apiProject(api)
                .codePayload("notes")
                .status(BountySubmissionStatus.PENDING)
                .submissionDate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(bountyRepository.findByIdWithBuyer(10)).thenReturn(Optional.of(bounty));
        when(bountySubmissionRepository.findAllByBountyIdWithDetails(10)).thenReturn(List.of(sub));
        when(bountySubmissionRepository.findByBountyIdAndSellerIdWithDetails(10, 2)).thenReturn(List.of(sub));

        List<BountySubmissionResponse> ownerView = bountyService.getBountySubmissions(10, 1);
        List<BountySubmissionResponse> sellerView = bountyService.getBountySubmissions(10, 2);

        assertEquals(1, ownerView.size());
        assertEquals(1, sellerView.size());
        verify(bountySubmissionRepository).findAllByBountyIdWithDetails(10);
        verify(bountySubmissionRepository).findByBountyIdAndSellerIdWithDetails(10, 2);
    }

    @Test
    void getBountyById_publicVisibleToGuest_pendingVisibleOnlyToOwner() {
        BountyEntity openBounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        BountyEntity pendingBounty = makeBounty(11, 1, "buyer_one", BountyStatus.PENDING);

        when(bountyRepository.findByIdWithBuyer(10)).thenReturn(Optional.of(openBounty));
        when(bountySubmissionRepository.countByBounty_Id(10)).thenReturn(3L);
        when(bountyRepository.findByIdWithBuyer(11)).thenReturn(Optional.of(pendingBounty));
        when(bountySubmissionRepository.countByBounty_Id(11)).thenReturn(0L);

        BountyResponse guestPublic = bountyService.getBountyById(10, null);
        assertEquals(3L, guestPublic.submissionsCount());
        assertEquals(1, guestPublic.buyerId());

        assertThrows(BountyNotFoundException.class, () -> bountyService.getBountyById(11, null));
        assertThrows(BountyNotFoundException.class, () -> bountyService.getBountyById(11, 2));

        BountyResponse ownerPending = bountyService.getBountyById(11, 1);
        assertEquals(BountyStatus.PENDING, ownerPending.status());
    }

    @Test
    void acceptSubmission_happyPath_updatesStatusesAndAwardsNetAfterFee() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        ApiProjectEntity api = makeApi(50, 2, "seller_two", ApiProjectStatus.PUBLISHED, "ACTIVE");
        api.setThumbnailUrl("https://example.com/thumb.png");
        api.getSeller().getUser().setFirstName("Ahmed");
        api.getSeller().getUser().setLastName("Mostafa");
        BountySubmissionEntity submission = BountySubmissionEntity.builder()
                .id(77)
                .bounty(bounty)
                .seller(api.getSeller())
                .apiProject(api)
                .codePayload("Ready")
                .status(BountySubmissionStatus.PENDING)
                .submissionDate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(bountySubmissionRepository.findByIdAndBountyIdWithDetails(77, 10))
                .thenReturn(Optional.of(submission));

        BountySubmissionResponse response = bountyService.acceptSubmission(10, 77, 1);

        assertEquals(BountySubmissionStatus.ACCEPTED, response.status());
        assertEquals("Ahmed Mostafa", response.sellerName());
        assertEquals("https://example.com/thumb.png", response.api().thumbnailUrl());
        assertEquals(BountyStatus.FULFILLED, bounty.getStatus());
        verify(bountySubmissionRepository).save(submission);
        verify(bountySubmissionRepository).closeOtherPendingSubmissions(
                eq(10), eq(77),
                eq(BountySubmissionStatus.PENDING),
                eq(BountySubmissionStatus.CLOSED),
                any(LocalDateTime.class)
        );
        verify(bountyRepository).save(bounty);
        verify(sellerRepository).addRevenue(2, new BigDecimal("450.00"));
    }

    @Test
    void acceptSubmission_smallReward_awardsNetWithoutFiveDollarMinimum() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        bounty.setRewardAmount(new BigDecimal("1.00"));
        ApiProjectEntity api = makeApi(50, 2, "seller_two", ApiProjectStatus.PUBLISHED, "ACTIVE");
        BountySubmissionEntity submission = BountySubmissionEntity.builder()
                .id(78)
                .bounty(bounty)
                .seller(api.getSeller())
                .apiProject(api)
                .status(BountySubmissionStatus.PENDING)
                .submissionDate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(bountySubmissionRepository.findByIdAndBountyIdWithDetails(78, 10))
                .thenReturn(Optional.of(submission));

        bountyService.acceptSubmission(10, 78, 1);

        verify(sellerRepository).addRevenue(2, new BigDecimal("0.90"));
    }

    @Test
    void acceptSubmission_nonOwner_throwsAccessDenied() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));

        assertThrows(AccessDeniedException.class, () -> bountyService.acceptSubmission(10, 77, 99));
        verify(sellerRepository, never()).addRevenue(any(), any());
    }

    @ParameterizedTest
    @EnumSource(value = BountyStatus.class, names = {"FULFILLED", "CLOSED"})
    void acceptSubmission_alreadyFulfilledOrClosed_throwsConflict(BountyStatus status) {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", status);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));

        assertThrows(BountyConflictException.class, () -> bountyService.acceptSubmission(10, 77, 1));
        verify(sellerRepository, never()).addRevenue(any(), any());
    }

    @ParameterizedTest
    @EnumSource(value = BountySubmissionStatus.class, names = {"ACCEPTED", "REJECTED", "CLOSED"})
    void acceptSubmission_nonPendingSubmission_throwsConflict(BountySubmissionStatus subStatus) {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        ApiProjectEntity api = makeApi(50, 2, "seller_two", ApiProjectStatus.PUBLISHED, "ACTIVE");
        BountySubmissionEntity submission = BountySubmissionEntity.builder()
                .id(77)
                .bounty(bounty)
                .seller(api.getSeller())
                .apiProject(api)
                .status(subStatus)
                .build();

        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(bountySubmissionRepository.findByIdAndBountyIdWithDetails(77, 10))
                .thenReturn(Optional.of(submission));

        assertThrows(BountyConflictException.class, () -> bountyService.acceptSubmission(10, 77, 1));
        verify(sellerRepository, never()).addRevenue(any(), any());
    }

    @Test
    void acceptSubmission_missingSubmission_throwsResourceNotFound() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(bountySubmissionRepository.findByIdAndBountyIdWithDetails(77, 10))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bountyService.acceptSubmission(10, 77, 1));
    }

    @Test
    void rejectSubmission_happyPath_marksRejectedWithoutRevenue() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        ApiProjectEntity api = makeApi(50, 2, "seller_two", ApiProjectStatus.PUBLISHED, "ACTIVE");
        BountySubmissionEntity submission = BountySubmissionEntity.builder()
                .id(77)
                .bounty(bounty)
                .seller(api.getSeller())
                .apiProject(api)
                .status(BountySubmissionStatus.PENDING)
                .submissionDate(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(bountySubmissionRepository.findByIdAndBountyIdWithDetails(77, 10))
                .thenReturn(Optional.of(submission));

        BountySubmissionResponse response = bountyService.rejectSubmission(10, 77, 1);

        assertEquals(BountySubmissionStatus.REJECTED, response.status());
        verify(bountySubmissionRepository).save(submission);
        verify(sellerRepository, never()).addRevenue(any(), any());
    }

    @Test
    void rejectSubmission_nonOwnerOrNonPending_throwsExpectedException() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        ApiProjectEntity api = makeApi(50, 2, "seller_two", ApiProjectStatus.PUBLISHED, "ACTIVE");
        BountySubmissionEntity rejectedSub = BountySubmissionEntity.builder()
                .id(77)
                .bounty(bounty)
                .seller(api.getSeller())
                .apiProject(api)
                .status(BountySubmissionStatus.REJECTED)
                .build();

        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(bountySubmissionRepository.findByIdAndBountyIdWithDetails(77, 10))
                .thenReturn(Optional.of(rejectedSub));

        assertThrows(AccessDeniedException.class, () -> bountyService.rejectSubmission(10, 77, 2));
        assertThrows(BountyConflictException.class, () -> bountyService.rejectSubmission(10, 77, 1));
    }

    @ParameterizedTest
    @EnumSource(value = BountyStatus.class, names = {"PENDING", "OPEN"})
    void closeBounty_pendingOrOpenByOwner_setsClosedAndClosesPendingSubmissions(BountyStatus initialStatus) {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", initialStatus);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));
        when(bountySubmissionRepository.countByBounty_Id(10)).thenReturn(2L);

        MyBountyResponse response = bountyService.closeBounty(10, 1);

        assertEquals(BountyStatus.CLOSED, response.status());
        assertEquals(2L, response.submissionsCount());
        verify(bountyRepository).save(bounty);
        verify(bountySubmissionRepository).closePendingSubmissions(
                eq(10),
                eq(BountySubmissionStatus.PENDING),
                eq(BountySubmissionStatus.CLOSED),
                any(LocalDateTime.class)
        );
    }

    @Test
    void closeBounty_nonOwner_throwsAccessDenied() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.OPEN);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));

        assertThrows(AccessDeniedException.class, () -> bountyService.closeBounty(10, 2));
        verify(bountyRepository, never()).save(any());
        verify(bountySubmissionRepository, never()).closePendingSubmissions(any(), any(), any(), any());
    }

    @ParameterizedTest
    @EnumSource(value = BountyStatus.class, names = {"FULFILLED", "CLOSED", "REJECTED"})
    void closeBounty_invalidStatus_throwsConflict(BountyStatus status) {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", status);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));

        assertThrows(BountyConflictException.class, () -> bountyService.closeBounty(10, 1));
        verify(bountyRepository, never()).save(any());
        verify(bountySubmissionRepository, never()).closePendingSubmissions(any(), any(), any(), any());
    }

    @Test
    void adminApprove_pendingBounty_transitionsToOpen() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.PENDING);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));

        AdminBountyDto result = adminBountyReviewService.approve(10);

        assertEquals(BountyStatus.OPEN, result.status());
        assertNull(result.rejectionReason());
        verify(bountyRepository).save(bounty);
    }

    @ParameterizedTest
    @EnumSource(value = BountyStatus.class, names = {"OPEN", "FULFILLED", "CLOSED", "REJECTED"})
    void adminApprove_nonPendingBounty_throwsConflict(BountyStatus status) {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", status);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));

        assertThrows(BountyConflictException.class, () -> adminBountyReviewService.approve(10));
        verify(bountyRepository, never()).save(any());
    }

    @Test
    void adminReject_pendingBounty_transitionsToRejectedAndStoresReason() {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", BountyStatus.PENDING);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));

        AdminBountyDto result = adminBountyReviewService.reject(10, "  Incomplete requirements  ");

        assertEquals(BountyStatus.REJECTED, result.status());
        assertEquals("Incomplete requirements", result.rejectionReason());
        assertEquals("Incomplete requirements", bounty.getRejectionReason());
        verify(bountyRepository).save(bounty);
    }

    @Test
    void adminReject_blankReason_failsValidationAndThrows() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        assertFalse(validator.validate(new RejectBountyRequest("   ")).isEmpty());

        assertThrows(IllegalArgumentException.class, () -> adminBountyReviewService.reject(10, "   "));
        verify(bountyRepository, never()).save(any());
    }

    @ParameterizedTest
    @EnumSource(value = BountyStatus.class, names = {"OPEN", "FULFILLED", "CLOSED", "REJECTED"})
    void adminReject_nonPendingBounty_throwsConflict(BountyStatus status) {
        BountyEntity bounty = makeBounty(10, 1, "buyer_one", status);
        when(bountyRepository.findByIdForUpdate(10)).thenReturn(Optional.of(bounty));

        assertThrows(BountyConflictException.class, () -> adminBountyReviewService.reject(10, "Not valid"));
        verify(bountyRepository, never()).save(any());
    }

    private BountyEntity makeBounty(Integer bountyId, Integer buyerId, String buyerUsername, BountyStatus status) {
        UserEntity buyerUser = UserEntity.builder()
                .id(buyerId)
                .username(buyerUsername)
                .email(buyerUsername + "@example.com")
                .build();
        BuyerEntity buyer = BuyerEntity.builder()
                .userId(buyerId)
                .user(buyerUser)
                .build();
        return BountyEntity.builder()
                .id(bountyId)
                .buyer(buyer)
                .title("Test Bounty")
                .requirements("Detailed requirements here")
                .rewardAmount(BigDecimal.valueOf(500))
                .status(status)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private ApiProjectEntity makeApi(
            Integer apiId,
            Integer sellerId,
            String sellerUsername,
            ApiProjectStatus state,
            String status
    ) {
        UserEntity sellerUser = UserEntity.builder()
                .id(sellerId)
                .username(sellerUsername)
                .email(sellerUsername + "@example.com")
                .build();
        SellerEntity seller = SellerEntity.builder()
                .userId(sellerId)
                .user(sellerUser)
                .build();
        return ApiProjectEntity.builder()
                .id(apiId)
                .seller(seller)
                .title("Weather API")
                .slug("weather-api")
                .shortDescription("5-day forecast")
                .state(state)
                .status(status)
                .build();
    }
}
