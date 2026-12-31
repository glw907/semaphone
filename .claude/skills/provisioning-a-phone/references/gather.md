# Gather everything first

Finish this before touching the phone. After it, nobody should have to look anything up, choose anything, or find a
password. If a build stops to ask for something that isn't on this list, add it here.

Answer every question in `person-template.toml`, and write the answers in the phone's `[phone.ID]` table in
`phones.toml`, in the private store (`~/Backups/semaphone/`). That table is "the person's file" in this skill. **It holds
no secret values.** Each credential in it is one of these:

- The title of an item in Geoff's password manager, for anything Geoff manages, such as the mail password for this phone.
  Read it on the laptop with `claude-pass`, following the `proton-pass` skill. This works whether or not the phone has
  Proton Pass.
- `person types it`, for anything only the person knows.

A new value from Geoff comes in through `secret-receive`. Nobody types a password into chat.

## Ask the person, in one sitting

1. Which optional apps from `apps.md` they want, and any app not listed there. A new app needs a source and a package
   name before the build starts.
2. Where they keep their passwords now, and whether they want a password manager on the phone. Proton Pass is an
   optional app, and `none` is a normal answer.
3. Whether their photos go to Immich or stay on the phone. For Immich, get the server address and the person's own
   account on it.
4. The first-screen apps, if not the default three, and the name each app should show.
5. Any app they want to hear, and any whose notifications they want off completely.
6. Any other change to the defaults: grayscale, quiet hours, screen timeout, text size, font, wallpaper. Show the person
   a picture of the home screen, because text size and font took several rounds on the first phone.
7. What must move from the old phone: WhatsApp chats, photos, texts, contacts that aren't synced.
8. Their full name as it should appear on mail they send. Thunderbird won't continue without one.

## Check each account

For every app that signs in, do this before the build:

- The person has the username and password with them, and they work on a computer where the service allows that.
- Its second factor is known. Record which kind: a code from an app, a text message, an email, or approval on another
  device. If codes come from an app, that app or a replacement must be on this phone's list. **An app that approves sign-ins from the old phone must be moved while that phone still works.**
- Recovery codes are saved, if the service gives them.

Without a password manager on the phone, the person types every password at the desk. Tell them how many sign-ins to
expect and to bring all of their passwords.

## Prepare or create

| Item | Why it's needed before the build |
| --- | --- |
| Password manager sign-in, with its second factor, if the person chose one | It's the first sign-in on the phone, and it fills in the rest |
| A separate mail password for this phone | A lost phone can then be cut off alone |
| Music server account | A regular account for the person. Never put an administrator's password on a phone |
| Immich account, if they chose Immich | A regular account for the person, on a server Geoff has agreed they can use. Never an administrator's |
| Immich API key for this phone, if they chose Immich | Immich Cloud Photos signs in with it. Make it in the person's own account, under **Account Settings** > **API Keys**, with only `user.read`, `album.read`, `asset.read`, `asset.view`, `asset.download`, and `person.read`. A lost phone's key can then be deleted alone |
| Wi-Fi name and password | First step after the install |
| SIM or eSIM, phone number, carrier account | WhatsApp and banks send codes to the number. Check how an eSIM is moved before the wipe |
| Screen lock PIN | The person picks it and types it themselves |
| mLauncher file | Built from the lists in `apps.md` and the person's file |
| Contacts and unknown-caller tones | Two audio files, the same on every phone unless the person's file says otherwise |
| Emergency contacts and medical details, if they want them | They show from the lock screen |

## Done when

- No field in the person's file is empty or says `ask`.
- Every item title in it opens an item in Geoff's password manager.
- Every app in it has a source, a package name, and a downloaded file with a recorded SHA-256.
- The person knows what they'll be asked to do at the desk, and has the old phone and SIM with them.
