package com.hush0k.traderlife.user.internal.enums;

public enum TraderRank {
    BEGINNER(0),
    AMATEUR(1_000),
    TRADER(10_000),
    PRO(100_000),
    EXPERT(1_000_000),
    LEGEND(10_000_000);

    private final long minProfit;

    TraderRank(long minProfit) {
        this.minProfit = minProfit;
    }

    public long getMinProfit() {
        return minProfit;
    }

    public static TraderRank fromProfit(long profit) {
        TraderRank result = BEGINNER;
        for (TraderRank rank : values()) {
            if (profit >= rank.minProfit) {
                result = rank;
            }
        }
        return result;
    }
}