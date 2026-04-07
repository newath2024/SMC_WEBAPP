package com.tradejournal.trade.domain;

import com.tradejournal.auth.domain.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Persisted storage for MT5 import preview data.
 *
 * Replaces the HttpSession-based approach to work correctly with
 * stateless JWT authentication (frontend sends Bearer tokens, no cookies).
 */
@Entity
@Table(name = "mt5_import_preview")
public class Mt5ImportPreview {

    @Id
    @Column(length = 36)
    private String id;

    /**
     * Version field for optimistic locking.
     * Hibernate automatically increments this on each update and throws
     * ObjectOptimisticLockingFailureException if the row was modified or
     * deleted by another transaction — preventing stale updates.
     */
    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "source_file_name")
    private String sourceFileName;

    @Column(name = "account_label")
    private String accountLabel;

    @Column(name = "setup_name")
    private String setupName;

    @Column(name = "default_htf")
    private String defaultHtf;

    @Column(name = "default_ltf")
    private String defaultLtf;

    @Column(name = "session_mode")
    private String sessionMode;

    @Column(name = "closed_position_count")
    private int closedPositionCount;

    @Column(name = "importable_count")
    private int importableCount;

    @Column(name = "duplicate_count")
    private int duplicateCount;

    @Column(name = "skipped_count")
    private int skippedCount;

    @Column(name = "pro_access")
    private boolean proAccess;

    @Column(name = "remaining_trade_slots")
    private long remainingTradeSlots;

    @Column(name = "can_import")
    private boolean canImport;

    @Column(name = "blocking_message")
    private String blockingMessage;

    /**
     * Serialized JSON array of ImportPreviewTrade objects.
     * Stored as TEXT in MySQL/PostgreSQL.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "preview_trades", columnDefinition = "json")
    private List<PreviewTradeJson> previewTrades = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getSourceFileName() {
        return sourceFileName;
    }

    public void setSourceFileName(String sourceFileName) {
        this.sourceFileName = sourceFileName;
    }

    public String getAccountLabel() {
        return accountLabel;
    }

    public void setAccountLabel(String accountLabel) {
        this.accountLabel = accountLabel;
    }

    public String getSetupName() {
        return setupName;
    }

    public void setSetupName(String setupName) {
        this.setupName = setupName;
    }

    public String getDefaultHtf() {
        return defaultHtf;
    }

    public void setDefaultHtf(String defaultHtf) {
        this.defaultHtf = defaultHtf;
    }

    public String getDefaultLtf() {
        return defaultLtf;
    }

    public void setDefaultLtf(String defaultLtf) {
        this.defaultLtf = defaultLtf;
    }

    public String getSessionMode() {
        return sessionMode;
    }

    public void setSessionMode(String sessionMode) {
        this.sessionMode = sessionMode;
    }

    public int getClosedPositionCount() {
        return closedPositionCount;
    }

    public void setClosedPositionCount(int closedPositionCount) {
        this.closedPositionCount = closedPositionCount;
    }

    public int getImportableCount() {
        return importableCount;
    }

    public void setImportableCount(int importableCount) {
        this.importableCount = importableCount;
    }

    public int getDuplicateCount() {
        return duplicateCount;
    }

    public void setDuplicateCount(int duplicateCount) {
        this.duplicateCount = duplicateCount;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public void setSkippedCount(int skippedCount) {
        this.skippedCount = skippedCount;
    }

    public boolean isProAccess() {
        return proAccess;
    }

    public void setProAccess(boolean proAccess) {
        this.proAccess = proAccess;
    }

    public long getRemainingTradeSlots() {
        return remainingTradeSlots;
    }

    public void setRemainingTradeSlots(long remainingTradeSlots) {
        this.remainingTradeSlots = remainingTradeSlots;
    }

    public boolean isCanImport() {
        return canImport;
    }

    public void setCanImport(boolean canImport) {
        this.canImport = canImport;
    }

    public String getBlockingMessage() {
        return blockingMessage;
    }

    public void setBlockingMessage(String blockingMessage) {
        this.blockingMessage = blockingMessage;
    }

    public List<PreviewTradeJson> getPreviewTrades() {
        return previewTrades;
    }

    public void setPreviewTrades(List<PreviewTradeJson> previewTrades) {
        this.previewTrades = previewTrades;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Flattened DTO for JSON serialization of preview trades.
     * Mirrors TradeImportService.ImportPreviewTrade fields.
     */
    public static class PreviewTradeJson {
        private String positionId;
        private String symbol;
        private String direction;
        private double volume;
        private LocalDateTime entryTime;
        private LocalDateTime exitTime;
        private double entryPrice;
        private double exitPrice;
        private double stopLoss;
        private double takeProfit;
        private double pnl;
        private String result;
        private String session;
        private String note;
        private boolean placeholderStopLoss;
        private boolean placeholderTakeProfit;
        private boolean duplicate;

        public PreviewTradeJson() {}

        public String getPositionId() { return positionId; }
        public void setPositionId(String positionId) { this.positionId = positionId; }
        public String getSymbol() { return symbol; }
        public void setSymbol(String symbol) { this.symbol = symbol; }
        public String getDirection() { return direction; }
        public void setDirection(String direction) { this.direction = direction; }
        public double getVolume() { return volume; }
        public void setVolume(double volume) { this.volume = volume; }
        public LocalDateTime getEntryTime() { return entryTime; }
        public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }
        public LocalDateTime getExitTime() { return exitTime; }
        public void setExitTime(LocalDateTime exitTime) { this.exitTime = exitTime; }
        public double getEntryPrice() { return entryPrice; }
        public void setEntryPrice(double entryPrice) { this.entryPrice = entryPrice; }
        public double getExitPrice() { return exitPrice; }
        public void setExitPrice(double exitPrice) { this.exitPrice = exitPrice; }
        public double getStopLoss() { return stopLoss; }
        public void setStopLoss(double stopLoss) { this.stopLoss = stopLoss; }
        public double getTakeProfit() { return takeProfit; }
        public void setTakeProfit(double takeProfit) { this.takeProfit = takeProfit; }
        public double getPnl() { return pnl; }
        public void setPnl(double pnl) { this.pnl = pnl; }
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
        public String getSession() { return session; }
        public void setSession(String session) { this.session = session; }
        public String getNote() { return note; }
        public void setNote(String note) { this.note = note; }
        public boolean isPlaceholderStopLoss() { return placeholderStopLoss; }
        public void setPlaceholderStopLoss(boolean placeholderStopLoss) { this.placeholderStopLoss = placeholderStopLoss; }
        public boolean isPlaceholderTakeProfit() { return placeholderTakeProfit; }
        public void setPlaceholderTakeProfit(boolean placeholderTakeProfit) { this.placeholderTakeProfit = placeholderTakeProfit; }
        public boolean isDuplicate() { return duplicate; }
        public void setDuplicate(boolean duplicate) { this.duplicate = duplicate; }
    }
}
