package com.uipilot.controller;

import com.uipilot.common.Result;
import com.uipilot.dto.request.ProjectCreateRequest;
import com.uipilot.dto.request.ProjectUpdateRequest;
import com.uipilot.dto.response.ProjectResponse;
import com.uipilot.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 项目控制器
 * 
 * @author UI Pilot Team
 */
@RestController
@RequestMapping("/api/v1/projects")
@Tag(name = "项目管理", description = "项目相关的API接口")
@RequiredArgsConstructor
public class ProjectController {
    
    private static final Logger log = LoggerFactory.getLogger(ProjectController.class);

    private final ProjectService projectService;

    @PostMapping
    @Operation(summary = "创建项目", description = "创建一个新的项目")
    @PreAuthorize("isAuthenticated()")
    public Result<ProjectResponse> createProject(@Valid @RequestBody ProjectCreateRequest request) {
        log.info("创建项目请求: {}", request.getName());
        ProjectResponse project = projectService.createProject(request);
        return Result.success(project);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新项目", description = "更新指定ID的项目信息")
    @PreAuthorize("isAuthenticated()")
    public Result<ProjectResponse> updateProject(
            @Parameter(description = "项目ID") @PathVariable Long id,
            @Valid @RequestBody ProjectUpdateRequest request) {
        log.info("更新项目请求, ID: {}", id);
        ProjectResponse project = projectService.updateProject(id, request);
        return Result.success(project);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取项目详情", description = "根据ID获取项目详细信息")
    public Result<ProjectResponse> getProjectById(
            @Parameter(description = "项目ID") @PathVariable Long id) {
        log.info("获取项目详情请求, ID: {}", id);
        ProjectResponse project = projectService.getProjectById(id);
        return Result.success(project);
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的项目列表", description = "获取当前用户的项目列表（分页）")
    @PreAuthorize("isAuthenticated()")
    public Result<Page<ProjectResponse>> getMyProjects(
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "createdAt") String sort,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String direction) {
        log.info("获取我的项目列表请求, page: {}, size: {}", page, size);
        
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<ProjectResponse> projects = projectService.getUserProjects(pageable);
        return Result.success(projects);
    }

    @GetMapping("/public")
    @Operation(summary = "获取公开项目列表", description = "获取所有公开的项目列表（分页）")
    public Result<Page<ProjectResponse>> getPublicProjects(
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "createdAt") String sort,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String direction) {
        log.info("获取公开项目列表请求, page: {}, size: {}", page, size);
        
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<ProjectResponse> projects = projectService.getPublicProjects(pageable);
        return Result.success(projects);
    }

    @GetMapping("/search")
    @Operation(summary = "搜索项目", description = "根据关键词搜索项目")
    public Result<Page<ProjectResponse>> searchProjects(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "createdAt") String sort,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String direction) {
        log.info("搜索项目请求, keyword: {}, page: {}, size: {}", keyword, page, size);
        
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
        
        Page<ProjectResponse> projects = projectService.searchProjects(keyword, pageable);
        return Result.success(projects);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除项目", description = "逻辑删除指定ID的项目")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> deleteProject(
            @Parameter(description = "项目ID") @PathVariable Long id) {
        log.info("删除项目请求, ID: {}", id);
        projectService.deleteProject(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新项目状态", description = "更新项目的状态")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> updateProjectStatus(
            @Parameter(description = "项目ID") @PathVariable Long id,
            @Parameter(description = "状态值") @RequestParam String status) {
        log.info("更新项目状态请求, ID: {}, status: {}", id, status);
        projectService.updateProjectStatus(id, status);
        return Result.success();
    }

    @PutMapping("/{id}/build-status")
    @Operation(summary = "更新项目构建状态", description = "更新项目的构建状态")
    @PreAuthorize("isAuthenticated()")
    public Result<Void> updateBuildStatus(
            @Parameter(description = "项目ID") @PathVariable Long id,
            @Parameter(description = "构建状态") @RequestParam String buildStatus) {
        log.info("更新项目构建状态请求, ID: {}, buildStatus: {}", id, buildStatus);
        projectService.updateBuildStatus(id, buildStatus);
        return Result.success();
    }

    @PostMapping("/{id}/copy")
    @Operation(summary = "复制项目", description = "复制指定ID的项目")
    @PreAuthorize("isAuthenticated()")
    public Result<ProjectResponse> copyProject(
            @Parameter(description = "项目ID") @PathVariable Long id) {
        log.info("复制项目请求, ID: {}", id);
        ProjectResponse project = projectService.copyProject(id);
        return Result.success(project);
    }

    @GetMapping("/{id}/export")
    @Operation(summary = "导出项目代码", description = "导出项目的代码文件")
    @PreAuthorize("isAuthenticated()")
    public Result<String> exportProjectCode(
            @Parameter(description = "项目ID") @PathVariable Long id) {
        log.info("导出项目代码请求, ID: {}", id);
        String code = projectService.exportProjectCode(id);
        return Result.success(code);
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取项目统计信息", description = "获取项目的统计信息")
    @PreAuthorize("isAuthenticated()")
    public Result<ProjectService.ProjectStatistics> getStatistics() {
        log.info("获取项目统计信息请求");
        ProjectService.ProjectStatistics statistics = projectService.getStatistics();
        return Result.success(statistics);
    }
}