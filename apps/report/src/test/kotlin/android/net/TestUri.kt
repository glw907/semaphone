package android.net

import android.os.Parcel

/**
 * An address for a test to pass. It sits in Android's package because `Uri`'s constructor is open
 * only there, and the test copy of Android returns null from everything that makes one.
 */
class TestUri(private val path: String) : Uri() {
    override fun getPath() = path

    override fun toString() = path

    override fun isHierarchical() = true

    override fun isRelative() = false

    override fun buildUpon() = Builder()

    override fun getPathSegments() = listOf(path)

    override fun getLastPathSegment() = path

    override fun getPort() = -1

    override fun getScheme() = null

    override fun getSchemeSpecificPart() = null

    override fun getEncodedSchemeSpecificPart() = null

    override fun getAuthority() = null

    override fun getEncodedAuthority() = null

    override fun getUserInfo() = null

    override fun getEncodedUserInfo() = null

    override fun getHost() = null

    override fun getEncodedPath() = null

    override fun getQuery() = null

    override fun getEncodedQuery() = null

    override fun getFragment() = null

    override fun getEncodedFragment() = null

    override fun describeContents() = 0

    override fun writeToParcel(dest: Parcel, flags: Int) = Unit
}
