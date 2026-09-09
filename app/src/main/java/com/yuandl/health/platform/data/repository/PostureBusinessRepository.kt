package com.yuandl.health.platform.data.repository

import com.yuandl.health.platform.data.model.PostureAnalysisResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 体态自测报告历史本地 mock 仓库。
 * 每次分析完成后调用 [addReport] 归档，供历史报告列表 / 详情读取。
 */
object PostureBusinessRepository {

    private val _reports = MutableStateFlow<List<PostureAnalysisResult>>(emptyList())
    val reports: StateFlow<List<PostureAnalysisResult>> = _reports.asStateFlow()

    fun addReport(result: PostureAnalysisResult) {
        _reports.value = listOf(result) + _reports.value
    }

    fun getReport(timestamp: String): PostureAnalysisResult? =
        _reports.value.find { it.timestamp == timestamp }

    fun deleteReport(timestamp: String) {
        _reports.value = _reports.value.filterNot { it.timestamp == timestamp }
    }

    fun clearReports() {
        _reports.value = emptyList()
    }
}
