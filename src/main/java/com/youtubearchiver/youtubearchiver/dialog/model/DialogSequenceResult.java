package com.youtubearchiver.youtubearchiver.dialog.model;

public class DialogSequenceResult<T>
{
    public final boolean result;
    public final T userData;

    public DialogSequenceResult(final boolean result, final T userData)
    {
        this.result = result;
        this.userData = userData;
    }
}
