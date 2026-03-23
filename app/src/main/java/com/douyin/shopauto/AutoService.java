package com.douyin.shopauto;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

public class AutoService extends AccessibilityService {
    
    private ClipboardMonitor clipboardMonitor;
    
    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        clipboardMonitor = new ClipboardMonitor(this, link -> {
            // 发送支付链接到服务端
            sendToServer(link);
        });
    }
    
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        AccessibilityNodeInfo rootNode = getRootInActiveWindow();
        if (rootNode == null) return;
        
        // 查找购买按钮
        findAndClickButton(rootNode, "立即购买");
        findAndClickButton(rootNode, "提交订单");
        
        // 提取支付链接
        extractPaymentLink(rootNode);
    }
    
    private void extractPaymentLink(AccessibilityNodeInfo node) {
        if (node.getText() != null) {
            String text = node.getText().toString();
            if (text.startsWith("alipay://") || text.startsWith("https://qr.alipay.com")) {
                sendToServer(text);
            }
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            extractPaymentLink(node.getChild(i));
        }
    }
    
    private void findAndClickButton(AccessibilityNodeInfo node, String text) {
        if (node.getText() != null && node.getText().toString().contains(text)) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            findAndClickButton(node.getChild(i), text);
        }
    }
    
    private void sendToServer(String paymentLink) {
        new Thread(() -> {
            try {
                java.net.URL url = new java.net.URL("http://43.162.112.203:5000/payment");
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                
                String json = "{\"url\":\"" + paymentLink.replace("\"", "\\\"") + "\"}";
                java.io.OutputStream os = conn.getOutputStream();
                os.write(json.getBytes());
                os.flush();
                os.close();
                
                conn.getResponseCode();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    @Override
    public void onInterrupt() {}
}
