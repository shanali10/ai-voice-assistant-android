package com.alienai.aivoiceassistant.Models;

public class HomeModel {

    int mainIcon;
    String homeTitle, homeDescription;

    public HomeModel(int mainIcon, String homeTitle, String homeDescription) {
        this.mainIcon = mainIcon;
        this.homeTitle = homeTitle;
        this.homeDescription = homeDescription;
    }

    public int getMainIcon() {
        return mainIcon;
    }

    public void setMainIcon(int mainIcon) {
        this.mainIcon = mainIcon;
    }

    public String getHomeTitle() {
        return homeTitle;
    }

    public void setHomeTitle(String homeTitle) {
        this.homeTitle = homeTitle;
    }

    public String getHomeDescription() {
        return homeDescription;
    }

    public void setHomeDescription(String homeDescription) {
        this.homeDescription = homeDescription;
    }
}
