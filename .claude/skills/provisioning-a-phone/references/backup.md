# Back up a phone before its wipe

For a phone someone already uses. This ran once, on stock Android 17, on 2026-12-29. Nothing has been restored from it
yet except contacts, which were already on the server.

Put the copy in the private store, `~/Backups/semaphone/`, in a folder with mode 700. It holds the person's messages
and photos, so never print its contents. After the wipe it is the only copy, so nobody deletes it without the owner's word.

## Copy

`semaphone copy PHONE` does steps 2 to 5 into a new folder and counts what it saved. It hasn't run on a phone yet.
Its app list names each app and version, and step 7 is still by hand.

1. **Find out whose phone it is.** `dumpsys account` names its accounts. Don't assume that a phone on the cable is
   the spare. Get the owner's agreement to the wipe.
2. **List the files:** `cd /sdcard && find DCIM Pictures Movies Download Recordings Documents Music Android/media -type f
   -print0 | xargs -0 stat -c "%s %Y %n"`. WhatsApp's files are in `Android/media`.
3. **Pull each folder** with `adb pull -a`, which keeps file times. The folders can be pulled at the same time.
4. **Save the databases** with `content query --uri` on each of these: `content://sms`, `content://mms`,
   `content://mms/part`, `content://mms-sms/canonical-addresses`, `content://call_log/calls`,
   `content://com.android.contacts/data`, and `content://com.android.contacts/raw_contacts`.
   Three more fill gaps the first copy left:
   - `content://mms/ID/addr` for each message ID, for who a picture or group message was with. Not yet run.
   - `content://mms-sms/conversations?simple=true`, for the list of threads. Not yet run.
   - `content://com.android.calendar/events`, for calendar events. Found in LineageOS's source
     (`CalendarProvider2.java:4939`). It also returns events that were deleted but not yet synced, with `deleted=1`.
     Not yet run.

   Android can leave a text out of these answers without saying so. For three hours it hides one that holds a
   sign-in code (`SmsProvider.java:577-584`), and it can hide chat messages marked restricted
   (`Telephony.java:292-330`). Whether it hides them from `adb` is not yet checked.
5. **Save message attachments** one at a time: `adb shell content read --uri content://mms/part/ID`, for every part
   that isn't `text/plain` or `application/smil`. The first copy used `adb exec-out`, which writes an error into the
   saved file as if it were the attachment.
6. **Build contact cards from the `data` table.** Reading `as_vcard` returned nothing.
7. **Copy each app's packages**, every path that `pm path` prints. Check which apps are really there, because one that
   everyone expected was not.
8. **Save the wallpaper.** `adb` can't read the original file. Take screenshots of the home screen in two launchers, so
   that each shows what the other's text covers, and combine them.

## Check

- Compare the phone's file list with the copy by size and time, and compare hashes. When several jobs write hashes, give
  each its own output file. Jobs sharing one file garbled it.
- Compare row counts. The files hold one `Row:` line for each record.
- Open an attachment and a photo. A copied file can be empty.
- Compare the contacts with the server, by number and address. If they are all there, there is nothing to restore.
- **Repeat the database queries and the file comparison just before the wipe.** Messages kept arriving between the first
  copy and the last.

Then remove the Google account and confirm that `dumpsys account` lists no `com.google` account.
