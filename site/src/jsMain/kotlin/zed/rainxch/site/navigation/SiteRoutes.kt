package zed.rainxch.site.navigation

import com.varabyte.kobweb.browser.uri.encodeURIComponent
import zed.rainxch.core.presentation.texts.TextKey
import zed.rainxch.core.presentation.texts.Texts
import zed.rainxch.site.resources.IconData
import zed.rainxch.site.resources.Icons

/** The address of each screen. */
object SiteRoutes {
    const val EXPLORE = "/"
    const val CHARTS = "/charts"
    const val SEARCH = "/search"
    const val PROFILE = "/profile"
    const val TWEAKS = "/tweaks"
    const val FAVOURITES = "/favourites"
    const val STARRED = "/starred"
    const val RECENTLY_VIEWED = "/recent"
    const val HIDDEN = "/hidden"
    const val HOST_TOKENS = "/host-tokens"
    const val SIGN_IN = "/sign-in"
    const val ABOUT = "/about"
    const val LICENSES = "/licenses"
    const val WHATS_NEW = "/whats-new"
    const val ANNOUNCEMENTS = "/announcements"

    /** A repository; [host] when it is not on GitHub. */
    fun repo(
        owner: String,
        name: String,
        host: String? = null,
        section: String? = null,
    ): String =
        "/repo/${encodeURIComponent(owner)}/${encodeURIComponent(name)}" +
            (section?.let { "/$it" } ?: "") +
            (host?.takeUnless { it == "github.com" }?.let { "?host=${encodeURIComponent(it)}" } ?: "")

    fun issue(
        owner: String,
        name: String,
        number: Int,
    ) = repo(owner, name, section = "issues/$number")

    /** The screens the app shows without its sidebar: the pages behind a repository, a chart or the settings. */
    fun hasSidebar(path: String): Boolean {
        val parts = path.trim('/').split('/')
        return when (parts.first()) {
            "category", "hidden", "about", "licenses" -> false
            "repo" -> parts.size <= 3
            else -> true
        }
    }

    fun developer(login: String) = "/developer/${encodeURIComponent(login)}"

    fun category(name: String) = "/category/${name.lowercase()}"

    fun search(query: String) = if (query.isEmpty()) SEARCH else "$SEARCH?q=${encodeURIComponent(query)}"

    fun markdown(url: String) = "/document?url=${encodeURIComponent(url)}"
}

/** The sections of the navigation. The phone's bar leaves Search out: Explore and the charts have a button for it. */
enum class Destination(
    val route: String,
    val title: TextKey,
    val kicker: TextKey,
    val icon: IconData,
    val iconSelected: IconData,
) {
    Explore(SiteRoutes.EXPLORE, Texts.bottom_nav_explore_title, Texts.sidebar_nav_explore_jp, Icons.Outlined.Explore, Icons.Filled.Explore),
    Charts(
        SiteRoutes.CHARTS,
        Texts.bottom_nav_top_charts_title,
        Texts.sidebar_nav_charts_jp,
        Icons.Outlined.Leaderboard,
        Icons.Filled.Leaderboard,
    ),
    Search(SiteRoutes.SEARCH, Texts.bottom_nav_search_title, Texts.sidebar_nav_search_jp, Icons.Outlined.Search, Icons.Filled.Search),
    Profile(SiteRoutes.PROFILE, Texts.bottom_nav_profile_title, Texts.sidebar_nav_you_jp, Icons.Outlined.Person2, Icons.Filled.Person2),
    ;

    companion object {
        fun of(path: String): Destination? = entries.find { it.route == path }
    }
}
