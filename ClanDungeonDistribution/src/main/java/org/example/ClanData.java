package org.example;

import java.util.*;

public class ClanData {
    private List<ClanMember> members = new ArrayList<>();
    private List<DungeonDay> dungeonDays = new ArrayList<>();

    public List<ClanMember> getMembers() { return members; }
    public void setMembers(List<ClanMember> members) { this.members = members; }

    public List<DungeonDay> getDungeonDays() { return dungeonDays; }
    public void setDungeonDays(List<DungeonDay> dungeonDays) { this.dungeonDays = dungeonDays; }
}

class ClanMember {
    private String name;
    private int totalAcp;
    private Set<String> participationDays = new HashSet<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getTotalAcp() { return totalAcp; }
    public void setTotalAcp(int totalAcp) { this.totalAcp = totalAcp; }

    public Set<String> getParticipationDays() { return participationDays; }
    public void setParticipationDays(Set<String> participationDays) {
        this.participationDays = participationDays;
    }
}

class DungeonDay {
    private String date;
    private boolean open;
    private long netCoins;
    private long dropCoins;
    private long sideDropCoins;
    private Set<String> participants = new HashSet<>();

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }

    public long getNetCoins() { return netCoins; }
    public void setNetCoins(long netCoins) { this.netCoins = netCoins; }

    public long getDropCoins() { return dropCoins; }
    public void setDropCoins(long dropCoins) { this.dropCoins = dropCoins; }

    public long getSideDropCoins() { return sideDropCoins; }
    public void setSideDropCoins(long sideDropCoins) { this.sideDropCoins = sideDropCoins; }

    public Set<String> getParticipants() { return participants; }
    public void setParticipants(Set<String> participants) {
        this.participants = participants;
    }
}