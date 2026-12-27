package ai.pskcodx.domain.chat

import ai.pskcodx.data.files.AttachedFiles
import ai.pskcodx.data.files.FileKinds
import ai.pskcodx.data.media.InlineMediaStore
import ai.pskcodx.data.remote.services.AgyModelService
import ai.pskcodx.domain.model.ChatAttachment

/** Bind trajectory processing to the current bridge and the app's live model registry. */
class TrajectoryEngine(toolPreviews: Boolean = false) : TrajectoryProcessor(toolPreviews, InlineMediaStore) {
    override fun resolveCloudModel(name: String) = AgyModelService.modelEnumForCloudName(name)
    override fun formatSize(bytes: Long) = FileKinds.formatSize(bytes)
    override fun attachedFiles(text: String, idPrefix: String) = extractAttachedFiles(text, idPrefix)
    override fun visiblePrompt(text: String) = ai.pskcodx.data.agent.PromptText.cleanTitle(text).trim()
}

internal fun extractAttachedFiles(text: String, idPrefix: String): List<ChatAttachment> =
    AttachedFiles.extract(text, idPrefix).second
