package com.worldline.wcs.web.casemanager.sensitiveinfoapproval.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.worldline.wcs.base.jpa.desensitization.DesensitizationApproval;
import com.worldline.wcs.base.jpa.desensitization.DesensitizationApprovalRepository;
import com.worldline.wcs.base.jpa.system.Position;
import com.worldline.wcs.base.jpa.system.PositionRepository;
import com.worldline.wcs.base.jpa.system.User;
import com.worldline.wcs.base.jpa.system.UserPosition;
import com.worldline.wcs.base.jpa.system.UserPositionRepository;
import com.worldline.wcs.base.jpa.system.UserRepository;
import com.worldline.wcs.base.model.WcsException;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalDecisionRequest;
import com.worldline.wcs.web.casemanager.sensitiveinfoapproval.dto.SensitiveInfoApprovalPendingFilter;
import com.worldline.wcs.web.context.CurrentRequestContextService;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class SensitiveInfoApprovalServiceTest {

    @Mock
    private DesensitizationApprovalRepository approvalRepository;
    @Mock
    private PositionRepository positionRepository;
    @Mock
    private UserPositionRepository userPositionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CurrentRequestContextService currentRequestContextService;

    @InjectMocks
    private SensitiveInfoApprovalService service;

    @Test
    void queryPendingLetsSpecialApproverSeeAllPendingRecords() {
        mockContext("leader", SensitiveInfoApprovalService.SPECIAL_APPROVER_POSITION_ID);
        DesensitizationApproval approval = approval("A1", "U1", SensitiveInfoApprovalStatus.PENDING.getCode());
        when(approvalRepository.findAll(anySpec(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(approval)));

        var page = service.queryPending(null);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(approvalRepository).findAll(anySpec(), pageableCaptor.capture());
        assertThat(page.list()).hasSize(1);
        assertThat(page.list().get(0).approvalStatusLabel()).isEqualTo("待审批");
        assertThat(pageableCaptor.getValue().getSort().toString()).isEqualTo("applyTime: DESC,id: DESC");
    }

    @Test
    void queryPendingUsesSubordinateUsersForNormalPosition() {
        mockContext("manager", "PARENT");
        UserPosition managerPosition = userPosition("manager", "PARENT");
        UserPosition subordinate = userPosition("agent", "CHILD");
        when(userPositionRepository.findByUserIdOrderByPositionId("manager")).thenReturn(List.of(managerPosition));
        when(positionRepository.findByParentPositionIdAndPositionIdNot("PARENT", "PARENT"))
                .thenReturn(List.of(position("CHILD", "PARENT")));
        when(positionRepository.findByParentPositionIdAndPositionIdNot("CHILD", "CHILD")).thenReturn(List.of());
        when(userPositionRepository.findByPositionIdOrderByUserId("CHILD")).thenReturn(List.of(subordinate));
        when(approvalRepository.findAll(anySpec(), any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        SearchCommonVO<SensitiveInfoApprovalPendingFilter> request = new SearchCommonVO<>();
        SensitiveInfoApprovalPendingFilter filters = new SensitiveInfoApprovalPendingFilter();
        filters.setApplyUserId("agent");
        request.setFilters(filters);
        service.queryPending(request);

        verify(userPositionRepository).findByPositionIdOrderByUserId("CHILD");
        verify(approvalRepository).findAll(anySpec(), any(Pageable.class));
    }

    @Test
    void queryPendingReturnsEmptyPageWhenNormalPositionHasNoSubordinateUsers() {
        mockContext("manager", "PARENT");
        when(userPositionRepository.findByUserIdOrderByPositionId("manager")).thenReturn(List.of(userPosition("manager", "PARENT")));
        when(positionRepository.findByParentPositionIdAndPositionIdNot("PARENT", "PARENT")).thenReturn(List.of());

        var page = service.queryPending(null);

        assertThat(page.total()).isZero();
        assertThat(page.list()).isEmpty();
        verify(approvalRepository, never()).findAll(anySpec(), any(Pageable.class));
    }

    @Test
    void approveUpdatesOnlyApprovalFieldsAndKeepsValidPeriodUntouched() {
        mockContext("manager", "PARENT");
        when(userPositionRepository.findByUserIdOrderByPositionId("manager")).thenReturn(List.of(userPosition("manager", "PARENT")));
        when(positionRepository.findByParentPositionIdAndPositionIdNot("PARENT", "PARENT"))
                .thenReturn(List.of(position("CHILD", "PARENT")));
        when(positionRepository.findByParentPositionIdAndPositionIdNot("CHILD", "CHILD")).thenReturn(List.of());
        when(userPositionRepository.findByPositionIdOrderByUserId("CHILD")).thenReturn(List.of(userPosition("agent", "CHILD")));
        User manager = new User();
        manager.setUserId("manager");
        manager.setUserNameCn("主管");
        when(userRepository.findFirstByUserId("manager")).thenReturn(Optional.of(manager));
        DesensitizationApproval approval = approval("A1", "agent", SensitiveInfoApprovalStatus.PENDING.getCode());
        when(approvalRepository.findById("A1")).thenReturn(Optional.of(approval));

        SensitiveInfoApprovalDecisionRequest request = new SensitiveInfoApprovalDecisionRequest();
        request.setApprovalIds(List.of("A1"));
        request.setApprovalAction(SensitiveInfoApprovalStatus.APPROVED.getCode());
        request.setApprovalReason("ok");
        var result = service.approve(request);

        assertThat(result.successCount()).isEqualTo(1);
        assertThat(result.failCount()).isZero();
        assertThat(approval.getApprovalStatus()).isEqualTo(SensitiveInfoApprovalStatus.APPROVED.getCode());
        assertThat(approval.getApproverId()).isEqualTo("manager");
        assertThat(approval.getApproverName()).isEqualTo("主管");
        assertThat(approval.getApprovalReason()).isEqualTo("ok");
        assertThat(approval.getApprovalTime()).isNotNull();
        assertThat(approval.getUpdateTime()).isNotNull();
        assertThat(approval.getValidStartTime()).isNull();
        assertThat(approval.getValidEndTime()).isNull();
        verify(approvalRepository).save(approval);
    }

    @Test
    void approveRejectsInvalidAction() {
        SensitiveInfoApprovalDecisionRequest request = new SensitiveInfoApprovalDecisionRequest();
        request.setApprovalIds(List.of("A1"));
        request.setApprovalAction("BAD");

        assertThatThrownBy(() -> service.approve(request))
                .isInstanceOf(WcsException.class)
                .hasMessage("审批动作无效");
    }

    @SuppressWarnings("unchecked")
    private Specification<DesensitizationApproval> anySpec() {
        return any(Specification.class);
    }

    private void mockContext(String userId, String positionId) {
        when(currentRequestContextService.currentUserId()).thenReturn(userId);
        when(currentRequestContextService.currentPositionId()).thenReturn(positionId);
    }

    private DesensitizationApproval approval(String id, String userId, String status) {
        DesensitizationApproval approval = new DesensitizationApproval();
        approval.setId(id);
        approval.setUserId(userId);
        approval.setUserName(userId + " name");
        approval.setContractNo("CN-" + id);
        approval.setCustomerName("Customer " + id);
        approval.setApprovalStatus(status);
        approval.setApplyTime(new Date());
        approval.setCreateTime(new Date());
        approval.setUpdateTime(new Date());
        return approval;
    }

    private UserPosition userPosition(String userId, String positionId) {
        UserPosition userPosition = new UserPosition();
        userPosition.setUserId(userId);
        userPosition.setPositionId(positionId);
        return userPosition;
    }

    private Position position(String positionId, String parentPositionId) {
        Position position = new Position();
        position.setPositionId(positionId);
        position.setParentPositionId(parentPositionId);
        return position;
    }
}
