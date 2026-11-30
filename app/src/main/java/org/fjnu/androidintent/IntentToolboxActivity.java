package org.fjnu.androidintent;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class IntentToolboxActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_intent_toolbox);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. 打开网页
        findViewById(R.id.btnOpenWeb).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.fjnu.edu.cn"));
            launchSafely(intent, "未找到可用的浏览器应用");
        });

        // 2. 打开拨号界面（预填号码，不直接拨打）
        findViewById(R.id.btnOpenDialer).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:10086"));
            launchSafely(intent, "未找到可用的拨号应用");
        });

        // 3. 编辑短信（预填收件人与内容，不直接发送）
        findViewById(R.id.btnSendSms).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:10086"));
            intent.putExtra("sms_body", "你好，这是来自 Android Intent 工具箱的测试短信。");
            launchSafely(intent, "未找到可用的短信应用");
        });

        // 4. 打开地图（搜索指定地址位置）
        findViewById(R.id.btnOpenMap).setOnClickListener(v -> {
            String location = Uri.encode("福建师范大学旗山校区");
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + location));
            launchSafely(intent, "未找到可用的地图应用");
        });

        // 5. 编辑邮件（预填收件人、主题与正文）
        findViewById(R.id.btnSendEmail).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:"));
            intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"example@fjnu.edu.cn"});
            intent.putExtra(Intent.EXTRA_SUBJECT, "Android Intent 实验测试邮件");
            intent.putExtra(Intent.EXTRA_TEXT, "你好，这是一封通过隐式 Intent 预填内容的测试邮件。");
            launchSafely(intent, "未找到可用的邮件客户端");
        });

        // 6. 分享文本（弹出系统分享选择器）
        findViewById(R.id.btnShareText).setOnClickListener(v -> {
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            sendIntent.putExtra(Intent.EXTRA_TEXT, "我正在完成 Android Intent 实验，这是通过隐式 Intent 分享的文本！");
            Intent shareChooser = Intent.createChooser(sendIntent, "分享文本到");
            launchSafely(shareChooser, "未找到可分享的目标应用");
        });

        // 7. 打开系统设置
        findViewById(R.id.btnOpenSettings).setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_SETTINGS);
            launchSafely(intent, "无法打开系统设置");
        });
    }

    /**
     * 安全启动隐式 Intent，处理目标应用缺失时的异常
     */
    private void launchSafely(Intent intent, String errorMessage) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
        }
    }
}