package xyz.mpv.rex.domain.qualities

import org.json.JSONArray
import xyz.mpv.rex.domain.ytdl.model.VideoQuality
import java.net.URL

/**
 * Lazy qualities by convention: an HTTP playlist item may expose
 * its quality/server list at "<item>/qualities" as JSON
 * [{label, height?, url}], urls relative to the item. Pure
 * parsing lives here so it can be unit tested without Android.
 */
object LazyQualities {
  fun qualitiesUrl(itemUrl: String): String = itemUrl.trimEnd('/') + "/qualities"

  fun parse(
    body: String,
    itemUrl: String,
  ): List<VideoQuality> {
    val array = JSONArray(body)
    return (0 until array.length()).map { index ->
      val item = array.getJSONObject(index)
      VideoQuality(
        id = "lazy-$index",
        label = item.optString("label", "Server " + (index + 1)),
        height = item.optInt("height", 0),
        videoUrl = URL(URL(itemUrl), item.getString("url")).toString(),
      )
    }
  }
}
