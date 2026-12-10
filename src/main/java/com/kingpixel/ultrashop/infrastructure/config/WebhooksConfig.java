package com.kingpixel.ultrashop.infrastructure.config;

import lombok.Data;

/**
 * Webhooks configuration POJO.
 */
@Data
public class WebhooksConfig {
  private String rotationWebhookUrl = "";
  private String maintenanceWebhookUrl = "";
  private String transactionWebhookUrl = "";
  private String buyWebhookUrl = "";
  private String sellWebhookUrl = "";
  private Boolean logBuyTransactions = true;
  private Boolean logSellTransactions = true;
  private Integer buyEmbedColor = 0x2ECC71;
  private Integer sellEmbedColor = 0xF39C12;

  public boolean isLogBuyTransactions() {
    return !Boolean.FALSE.equals(logBuyTransactions);
  }

  public boolean isLogSellTransactions() {
    return !Boolean.FALSE.equals(logSellTransactions);
  }

  public int getResolvedBuyEmbedColor() {
    return buyEmbedColor != null ? buyEmbedColor : 0x2ECC71;
  }

  public int getResolvedSellEmbedColor() {
    return sellEmbedColor != null ? sellEmbedColor : 0xF39C12;
  }
}
