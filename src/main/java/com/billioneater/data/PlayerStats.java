package com.billioneater.data;

public final class PlayerStats {
    private String playerName;
    private long balance;
    private long blocksEaten;

    public PlayerStats(String playerName) {
        this.playerName = playerName;
    }

    public String getPlayerName() { return playerName; }
    public long getBalance() { return balance; }
    public long getBlocksEaten() { return blocksEaten; }

    public void setPlayerName(String playerName) {
        if (playerName != null && !playerName.isBlank()) this.playerName = playerName;
    }

    public void setBalance(long balance) { this.balance = Math.max(0L, balance); }
    public void setBlocksEaten(long blocksEaten) { this.blocksEaten = Math.max(0L, blocksEaten); }

    public void addBlock(long reward) {
        if (reward > 0L) balance = saturatingAdd(balance, reward);
        blocksEaten = saturatingAdd(blocksEaten, 1L);
    }

    public void loseBalance() { balance = 0L; }

    private static long saturatingAdd(long left, long right) {
        if (right > 0L && left > Long.MAX_VALUE - right) return Long.MAX_VALUE;
        return left + right;
    }
}
