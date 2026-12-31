package io.github.glw907.semaphone.probe

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/** Every element of the app's manifest, in order. */
fun manifestElements(): List<Element> {
    val all = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(File("src/main/AndroidManifest.xml"))
        .getElementsByTagName("*")
    return (0 until all.length).map { all.item(it) as Element }
}

operator fun Element.get(attribute: String): String = getAttribute("android:$attribute")
