package io.github.glw907.semaphone.example

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import io.github.glw907.semaphone.design.stack.PageStack
import io.github.glw907.semaphone.design.stack.rememberPageStack
import kotlinx.serialization.Serializable

@Serializable
internal data object Contacts : NavKey

// A key carries the name too, so that a page has its title before anything is read. The person page
// then shows the name it read, and a question asks about the name that page showed.
//
// LineageOS saves the keys and can give them back days later, so an id in one has to last, and must
// never come to mean somebody else. Neither id of a real contact is that safe. Its row number and
// its `LOOKUP_KEY` can both change. Once the contact is gone, LineageOS's search by that key can
// find another contact with the same name, and a question would then delete the wrong person. The
// spec of an app for real contacts has to settle how it knows a person again. Besides these keys,
// the saves in [People], [PersonViewModel], the view models of the two questions, the list in
// `ContactsScreen.kt`, and `onFinish` below go by the id.

@Serializable
internal data class OnePerson(val id: Int, val name: String) : NavKey

@Serializable
internal data class ClearHistory(val id: Int, val name: String) : NavKey

@Serializable
internal data class DeletePerson(val id: Int, val name: String) : NavKey

/** Every page of the app. No page changes the stack itself. */
@Composable
internal fun ExamplePages(people: People) {
    val stack = rememberPageStack(Contacts)
    PageStack(stack) { key ->
        when (key) {
            Contacts -> ContactsPage(people, onOpen = { stack.add(OnePerson(it.id, it.name)) })

            is OnePerson ->
                PersonPage(
                    key,
                    people,
                    onClearHistory = { stack.add(ClearHistory(it.id, it.name)) },
                    onDelete = { stack.add(DeletePerson(it.id, it.name)) }
                )

            is ClearHistory -> ClearHistoryPage(key, people, onClose = { stack.remove(key) })

            is DeletePerson ->
                DeletePersonPage(
                    key,
                    people,
                    onClose = { stack.remove(key) },
                    // The person's page goes too, because there is nobody left to show on it.
                    onFinish = {
                        stack.removeAll { it == key || (it is OnePerson && it.id == key.id) }
                    }
                )

            // Only the kind of key, because a key can hold a name and this goes in the log.
            else -> error("No page for ${key::class.simpleName}")
        }
    }
}
