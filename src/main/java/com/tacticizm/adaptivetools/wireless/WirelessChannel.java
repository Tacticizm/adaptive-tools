package com.tacticizm.adaptivetools.wireless;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** One named channel. The owner can permit other players; everyone else is refused. */
public final class WirelessChannel {
    public final UUID id;
    public String name;
    public final ChannelKind kind;
    public final UUID owner;
    public final String ownerName;
    public final Set<UUID> permitted = new HashSet<>();
    /** Energy lives on the channel, so breaking a transmitter or gate keeps it. */
    public long energy;
    /** Public channels can be used by anyone. Private channels stay owner-only. */
    public boolean open;
    public int inThisTick;
    public int outThisTick;

    public WirelessChannel(UUID id, String name, ChannelKind kind, UUID owner, String ownerName) {
        this.id = id;
        this.name = name;
        this.kind = kind;
        this.owner = owner;
        this.ownerName = ownerName;
    }

    public boolean allows(UUID player) {
        return player != null && (open || owner.equals(player) || permitted.contains(player));
    }
}
