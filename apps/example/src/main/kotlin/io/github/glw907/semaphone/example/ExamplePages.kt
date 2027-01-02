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
// LineageOS saves the keys and can give them back days later, so an id in one has to last. Neither
// of a real contact's ids does: its row number can change, and so can its `LOOKUP_KEY`, as when the
// contact is renamed. An app for those finds the person with `ContactsContract.Contacts`'s
// `lookupContact`. It also changes the two places that compare ids, which are [PersonViewModel] and
// `onFinish` below.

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

            else -> error("No page for $key")
        }
    }
}
