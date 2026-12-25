package com.youtubearchiver.youtubearchiver.utility;

import java.util.function.Function;

public class FXTask<TIn, TOut>
{
    private final Function<TIn, TOut> function;
    private final TIn input;

    public FXTask(Function<TIn, TOut> function, TIn input)
    {
        this.function = function;
        this.input = input;
    }

    public TOut run()
    {
        return function.apply(this.input);
    }
}
