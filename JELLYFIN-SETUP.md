# Play your own movies in Cue (Windows PC)

You do this once. It takes about 15 minutes.

## 1. Install Jellyfin on your PC
1. On your PC, go to **jellyfin.org/downloads** and choose **Windows**.
2. Download the installer and run it. Click Next through every screen (the default choices are fine).
3. When Windows asks about the firewall, tick **Private networks** and click **Allow**.
4. When it finishes, your web browser opens Jellyfin. If it doesn't, go to **localhost:8096**.

## 2. Set it up and add your movies
1. Pick your language, then create a **username** and **password**. Write them down; Cue needs them.
2. On **Set up your media libraries**, click **Add Media Library**.
3. Content type: **Movies**. Click the **+** next to Folders and pick the folder where your movie files are.
4. Click OK, then Next through the rest, then **Finish**. Jellyfin now scans your movies and finds their posters.

Tip: name files like `Movie Title (2010).mp4` so Jellyfin finds the right poster.

## 3. Find your PC's address
1. On the PC, open **Settings > Network & internet**, click **Wi-Fi** (or **Ethernet**), then your network's properties.
2. Find **IPv4 address**. It looks like `192.168.1.23`.
3. Your server address is that number plus `:8096`, for example `192.168.1.23:8096`.

## 4. Connect Cue
1. On your Firestick, open Cue and choose **My PC** in the menu.
2. Type the server address, your Jellyfin username and password, then choose **Connect**.
3. Your movies appear at the top of Home, with posters, and play right in Cue.

## If something doesn't work
- The PC must be **on**, and on the **same Wi-Fi** as the Firestick.
- If Cue can't find the server, check the address and allow Jellyfin through the Windows firewall (Windows Security > Firewall > Allow an app > Jellyfin, Private).
- Big or unusual files (like MKV) get converted on the fly by your PC. That needs a reasonably fast PC; the first seconds may take a moment.
