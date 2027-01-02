package io.github.glw907.semaphone.dialer

import java.io.File
import java.util.Properties
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/** Every element of a manifest, in order. */
internal fun manifest(file: File): List<Element> {
    val all = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        .getElementsByTagName("*")
    return (0 until all.length).map { all.item(it) as Element }
}

/** The manifest that is built into the app, with what each library adds. */
internal fun mergedManifest(): List<Element> {
    val config = Properties()
    checkNotNull(ClassLoader.getSystemResourceAsStream("com/android/tools/test_config.properties"))
        .use(config::load)
    return manifest(File(config.getProperty("android_merged_manifest")))
}

internal fun List<Element>.named(tag: String) = filter { it.tagName == tag }

/** What is inside one element. */
internal fun Element.inside(tag: String): List<Element> {
    val all = getElementsByTagName(tag)
    return (0 until all.length).map { all.item(it) as Element }
}

internal operator fun Element.get(attribute: String): String = getAttribute("android:$attribute")
