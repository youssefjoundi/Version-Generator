package ma.pcard.versiongenerator.model

data class GitHubRelease(
    val id: Long,
    val tagName: String,
    val name: String,
    val body: String,
    val htmlUrl: String,
    val createdAt: String,
    val assets: List<GitHubAsset> = emptyList()
)

data class GitHubAsset(
    val id: Long,
    val name: String,
    val browserDownloadUrl: String,
    val size: Long
)
