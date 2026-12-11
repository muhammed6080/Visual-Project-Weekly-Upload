package model;

import java.util.ArrayList;

public class ProfileManager {
    //tüm oyuncular listemiz
    private ArrayList<UserProfile> profiles;
    //şu an oynayan aktif olan oyuncumuz
    private UserProfile activeProfile;

    public ProfileManager() {
        profiles = new ArrayList<>();
        activeProfile = null;
    }

    public UserProfile loginOrCreate(String username) {
        if (username == null) {
            return null;
        }
        //4. haftada | veriler bu işaretle ayırcaz
        String cleanName = username.trim().replace("|", "");
        if (cleanName.isEmpty()) {
            return null;
        }
        for (UserProfile p : profiles) {
            if (p.getUsername().equalsIgnoreCase(cleanName)) {
                activeProfile = p;
                return p;
            }
        }
        // döngü bitti eşleşme yok bu yeni ouyuncu
        UserProfile newProfile = new UserProfile(cleanName, 0, 0, 0, 0, 0, 0, 0, "0000000");
        profiles.add(newProfile);
        activeProfile = newProfile;
        return newProfile;
    }

    public UserProfile getActiveProfile() {
        return activeProfile;
    }
    // profil listesini verir
    public ArrayList<UserProfile> getAllProfiles() {
        return profiles;
    }
    // sadece isimlerden oluşan listemiz 
    public ArrayList<String> getAllUsernames() {
        ArrayList<String> names = new ArrayList<>();
        for (UserProfile p : profiles) {
            names.add(p.getUsername());
        }
        return names;
    }
    
    public void setProfiles(ArrayList<UserProfile> loaded) {
        if (loaded == null) {
            profiles = new ArrayList<>();
        } else {
            profiles = loaded;
        }
        activeProfile = null;
    }
}
