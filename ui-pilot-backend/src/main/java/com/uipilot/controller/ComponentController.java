package com.uipilot.controller;

import com.uipilot.dto.request.ComponentCreateRequest;
import com.uipilot.dto.request.ComponentUpdateRequest;
import com.uipilot.dto.response.ComponentResponse;
import com.uipilot.service.ComponentService;
import com.uipilot.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 组件控制器
 * 
 * @author UI Pilot Team
 */
@RestController
@RequestMapping("/api/v1/components")
@RequiredArgsConstructor
@Tag(name = "组件管理", description = "组件相关接口")
public class ComponentController {

    private final ComponentService componentService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "创建组件", description = "创建新的UI组件")
    public Result<ComponentResponse> createComponent(@RequestBody ComponentCreateRequest request) {
        ComponentResponse component = componentService.createComponent(request);
        return Result.success(component);
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "更新组件", description = "更新指定ID的组件信息")
    public Result<ComponentResponse> updateComponent(
            @PathVariable Long id,
            @RequestBody ComponentUpdateRequest request) {
        ComponentResponse component = componentService.updateComponent(id, request);
        return Result.success(component);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取组件详情", description = "根据ID获取组件详细信息")
    public Result<ComponentResponse> getComponentById(@PathVariable Long id) {
        ComponentResponse component = componentService.getComponentById(id);
        return Result.success(component);
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "获取我的组件列表", description = "获取当前用户的组件列表")
    public Result<Page<ComponentResponse>> getUserComponents(
            @Parameter(description = "页码", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段", example = "createdAt") @RequestParam(defaultValue = "createdAt") String sort,
            @Parameter(description = "排序方向", example = "desc") @RequestParam(defaultValue = "desc") String direction) {
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<ComponentResponse> components = componentService.getUserComponents(pageable);
        return Result.success(components);
    }

    @GetMapping("/public")
    @Operation(summary = "获取公开组件列表", description = "获取所有公开的组件列表")
    public Result<Page<ComponentResponse>> getPublicComponents(
            @Parameter(description = "页码", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段", example = "createdAt") @RequestParam(defaultValue = "createdAt") String sort,
            @Parameter(description = "排序方向", example = "desc") @RequestParam(defaultValue = "desc") String direction) {
        
        Sort.Direction sortDirection = Sort.Direction.fromString(direction);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<ComponentResponse> components = componentService.getPublicComponents(pageable);
        return Result.success(components);
    }

    @GetMapping("/popular")
    @Operation(summary = "获取热门组件列表", description = "按下载和收藏次数排序的热门组件列表")
    public Result<Page<ComponentResponse>> getPopularComponents(
            @Parameter(description = "页码", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "downloadCount", "favoriteCount"));
        Page<ComponentResponse> components = componentService.getPopularComponents(pageable);
        return Result.success(components);
    }

    @GetMapping("/latest")
    @Operation(summary = "获取最新组件列表", description = "按创建时间排序的最新组件列表")
    public Result<Page<ComponentResponse>> getLatestComponents(
            @Parameter(description = "页码", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ComponentResponse> components = componentService.getLatestComponents(pageable);
        return Result.success(components);
    }

    @GetMapping("/search")
    @Operation(summary = "搜索组件", description = "根据关键词搜索组件")
    public Result<Page<ComponentResponse>> searchComponents(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "页码", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ComponentResponse> components = componentService.searchComponents(keyword, pageable);
        return Result.success(components);
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "按分类获取组件", description = "根据分类获取组件列表")
    public Result<Page<ComponentResponse>> getComponentsByCategory(
            @PathVariable String category,
            @Parameter(description = "页码", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ComponentResponse> components = componentService.getComponentsByCategory(category, pageable);
        return Result.success(components);
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "按类型获取组件", description = "根据类型获取组件列表")
    public Result<Page<ComponentResponse>> getComponentsByType(
            @PathVariable String type,
            @Parameter(description = "页码", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ComponentResponse> components = componentService.getComponentsByType(type, pageable);
        return Result.success(components);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "删除组件", description = "删除指定ID的组件")
    public Result<Void> deleteComponent(@PathVariable Long id) {
        componentService.deleteComponent(id);
        return Result.success();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "更新组件状态", description = "更新组件的状态")
    public Result<Void> updateComponentStatus(
            @PathVariable Long id,
            @Parameter(description = "状态值", example = "PUBLISHED") @RequestParam String status) {
        componentService.updateComponentStatus(id, status);
        return Result.success();
    }

    @PatchMapping("/{id}/public")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "更新组件公开状态", description = "更新组件的公开状态")
    public Result<Void> updateComponentPublicStatus(
            @PathVariable Long id,
            @Parameter(description = "是否公开", example = "true") @RequestParam Boolean isPublic) {
        componentService.updateComponentPublicStatus(id, isPublic);
        return Result.success();
    }

    @PostMapping("/{id}/download")
    @Operation(summary = "增加下载次数", description = "增加组件的下载次数")
    public Result<Void> incrementDownloadCount(@PathVariable Long id) {
        componentService.incrementDownloadCount(id);
        return Result.success();
    }

    @PostMapping("/{id}/favorite")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "增加收藏次数", description = "增加组件的收藏次数")
    public Result<Void> incrementFavoriteCount(@PathVariable Long id) {
        componentService.incrementFavoriteCount(id);
        return Result.success();
    }

    @PostMapping("/{id}/copy")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "复制组件", description = "复制指定ID的组件")
    public Result<ComponentResponse> copyComponent(@PathVariable Long id) {
        ComponentResponse component = componentService.copyComponent(id);
        return Result.success(component);
    }

    @GetMapping("/statistics")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "获取组件统计信息", description = "获取组件相关的统计信息")
    public Result<ComponentService.ComponentStatistics> getStatistics() {
        ComponentService.ComponentStatistics statistics = componentService.getStatistics();
        return Result.success(statistics);
    }
}