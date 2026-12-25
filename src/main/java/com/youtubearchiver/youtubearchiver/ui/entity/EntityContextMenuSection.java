package com.youtubearchiver.youtubearchiver.ui.entity;

public enum EntityContextMenuSection
{
    Main(0),
    Comments(1),
    LocalComments(2),
    Groups(3),
    Tracking(4),
    UpdateDelete(5);

    private final int value;

    EntityContextMenuSection(int value)
    {
        this.value = value;
    }

    public int getValue()
    {
        return this.value;
    }

    public boolean hasGrouping()
    {
        switch (this.value)
        {
            case 0: return false;
            case 1: return false;
            case 2: return true;
            case 3: return true;
            case 4: return true;
            case 5: return false;
            default:
                throw new IllegalArgumentException("Unhandled EntityContextMenuSection value: " + this.value);
        }
    }

    /// Returns the menu header for the specific item group (see hasGrouping)
    public String getGroupName()
    {
        switch (this.value)
        {
            case 0: return null;
            case 1: return null;
            case 2: return "Comments (local)";
            case 3: return "Groups";
            case 4: return "Mark";
            case 5: return null;
            default:
                throw new IllegalArgumentException("Unhandled EntityContextMenuSection value: " + this.value);
        }
    }
}
