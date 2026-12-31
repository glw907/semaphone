"""The laptop tool that installs, checks, and copies a Semaphone over the cable."""


class SemaphoneError(Exception):
    """A reason the tool can't go on. Its text is shown to the person running it.

    The text never holds a row of someone's data, or an id or a serial that wasn't typed.
    """
