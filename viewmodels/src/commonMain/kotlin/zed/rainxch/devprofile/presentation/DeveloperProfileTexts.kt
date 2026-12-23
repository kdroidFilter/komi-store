package zed.rainxch.devprofile.presentation

import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.devprofile.domain.model.ContributionDay
import zed.rainxch.devprofile.domain.model.DeveloperProfile
import zed.rainxch.devprofile.domain.model.RepoFilterType
import zed.rainxch.devprofile.domain.model.RepoSortType

val RepoFilterType.labelText: TextKey
    get() =
        when (this) {
            RepoFilterType.WITH_RELEASES -> Texts.filter_with_releases
            RepoFilterType.WITH_INSTALLABLE -> Texts.filter_with_installable
            RepoFilterType.INSTALLED -> Texts.filter_installed
            RepoFilterType.FAVORITES -> Texts.filter_favorites
        }

val RepoFilterType.emptyText: TextKey
    get() =
        when (this) {
            RepoFilterType.WITH_RELEASES -> Texts.no_repos_with_releases
            RepoFilterType.WITH_INSTALLABLE -> Texts.no_repos_with_installable
            RepoFilterType.INSTALLED -> Texts.no_installed_repos
            RepoFilterType.FAVORITES -> Texts.no_favorite_repos
        }

val RepoSortType.labelText: TextKey
    get() =
        when (this) {
            RepoSortType.UPDATED -> Texts.sort_recently_updated
            RepoSortType.STARS -> Texts.sort_most_stars
            RepoSortType.NAME -> Texts.sort_name
        }

/** A piece of a bio: a mention when it has a [login]. */
class BioPart(
    val text: String,
    val login: String? = null,
)

private val MentionRegex = Regex("(?<![A-Za-z0-9-])@([A-Za-z0-9](?:[A-Za-z0-9-]{0,38}[A-Za-z0-9])?)")

fun bioParts(bio: String): List<BioPart> =
    buildList {
        var cursor = 0
        for (match in MentionRegex.findAll(bio)) {
            if (match.range.first > cursor) add(BioPart(bio.substring(cursor, match.range.first)))
            add(BioPart(match.value, match.groupValues[1]))
            cursor = match.range.last + 1
        }
        if (cursor < bio.length) add(BioPart(bio.substring(cursor)))
    }

/** Something the card of the links shows; [login] when it leads to another profile, [url] to the web. */
class IdentityLink(
    val text: String,
    val login: String? = null,
    val url: String? = null,
)

val DeveloperProfile.companyLink: IdentityLink?
    get() =
        company?.trim()?.takeIf { it.isNotEmpty() }?.let { name ->
            IdentityLink(name, login = name.removePrefix("@").takeIf { name.startsWith("@") && name.length > 1 })
        }

val DeveloperProfile.blogLink: IdentityLink?
    get() =
        blog?.takeIf { it.isNotBlank() }?.let {
            IdentityLink(it.removePrefix("https://").removePrefix("http://"), url = if (it.startsWith("http")) it else "https://$it")
        }

val DeveloperProfile.twitterLink: IdentityLink?
    get() = twitterUsername?.takeIf { it.isNotBlank() }?.let { IdentityLink("@$it", url = "https://twitter.com/$it") }

/** The row of the calendar's first day, from 0 for a Sunday. */
fun firstWeekday(days: List<ContributionDay>): Int = days.firstOrNull()?.date?.let(::dateToDayOfWeek) ?: 0

private fun dateToDayOfWeek(iso: String): Int {
    val parts = iso.split('-').map { it.toIntOrNull() ?: return 0 }
    if (parts.size != 3) return 0
    val (year, month, day) = parts
    return zellerDayOfWeek(year, month, day)
}

private fun zellerDayOfWeek(
    year: Int,
    month: Int,
    day: Int,
): Int {
    var y = year
    var m = month
    if (m < 3) {
        m += 12
        y -= 1
    }
    val k = y % 100
    val j = y / 100
    val h = (day + (13 * (m + 1)) / 5 + k + k / 4 + j / 4 + 5 * j) % 7
    return (h + 6) % 7
}
