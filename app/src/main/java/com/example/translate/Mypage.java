package com.example.translate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.translate.Account;
import com.example.translate.ExternalAccountUtil;
import de.hdodenhof.circleimageview.CircleImageView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class Mypage extends AppCompatActivity {

    private CircleImageView ivAvatar;
    private TextView tvUsername;
    private static final int REQUEST_AVATAR = 100;
    private TextView tvViewHistory, tvDeleteHistory;
    // 👇 必须加这两个常量！
    private static final int REQUEST_CROP = 101;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mypage);

        tvViewHistory = findViewById(R.id.showhistory);
        tvDeleteHistory = findViewById(R.id.deletehistory);
        ivAvatar = findViewById(R.id.iv_avatar);
        tvUsername = findViewById(R.id.tv_username);

        showUserName();
        loadUserAvatar(); // 加载账号绑定的头像

        // 点击头像 → 打开图库（不用改）
        ivAvatar.setOnClickListener(v -> openGallery());

        // 关于我们
        findViewById(R.id.layout_about).setOnClickListener(v -> {
            Intent intent = new Intent(Mypage.this, AboutActivity.class);
            startActivity(intent);
        });

        // 退出登录
        findViewById(R.id.btn_logout).setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("退出登录")
                    .setMessage("确定退出？")
                    .setPositiveButton("确定", (dialog, which) -> {
                        ExternalAccountUtil.logout(this);
                        Intent intent = new Intent(this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });

        tvViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(Mypage.this, HistoryRecordActivity.class);
            startActivity(intent);
        });

        tvDeleteHistory.setOnClickListener(v -> {
            // 弹出确认对话框
            new androidx.appcompat.app.AlertDialog.Builder(Mypage.this)
                    .setTitle("确认清空")
                    .setMessage("确定要清空所有历史记录吗？此操作不可恢复！")
                    .setPositiveButton("确定", (dialog, which) -> {
                        // 用户点确定 → 执行删除
                        SPUtil.clearHistoryList(Mypage.this);
                        Toast.makeText(Mypage.this, "历史记录已清空", Toast.LENGTH_SHORT).show();

                        // 可选：如果你页面有刷新列表的方法，这里可以调用一下
                        // loadHistoryData();
                    })
                    .setNegativeButton("取消", (dialog, which) -> {
                        // 用户点取消 → 关闭弹窗，不执行删除
                        dialog.dismiss();
                    })
                    .setCancelable(false) // 禁止点击空白处关闭，必须手动选择
                    .show();
        });
    }

    // 显示用户名
    private void showUserName() {
        Account account = ExternalAccountUtil.getAccount(this);
        if (account != null) {
            tvUsername.setText(account.getUsername());
        } else {
            tvUsername.setText("未登录");
        }
    }

    // 加载账号绑定的头像
    private void loadUserAvatar() {
        Account account = ExternalAccountUtil.getAccount(this);
        if (account == null) return;
        String path = account.getAvatarPath();
        if (path == null || path.isEmpty()) return;
        File file = new File(path);
        if (file.exists()) {
            ivAvatar.setImageURI(Uri.fromFile(file));
        }
    }

    // ===================== 1. 打开相册 =====================
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_AVATAR);
    }

    // ===================== 2. 图片选择 + 系统裁剪（支持拖动） =====================
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri sourceUri = data.getData();

            // 选择图片后 → 直接跳系统裁剪页面（圆形、可拖动）
            if (requestCode == REQUEST_AVATAR) {
                startAvatarCrop(sourceUri);
            }

            // 裁剪完成 → 显示并保存
            else if (requestCode == REQUEST_CROP) {
                try {
                    Bitmap bitmap = data.getParcelableExtra("data");
                    ivAvatar.setImageBitmap(bitmap);

                    // 保存到本地
                    String path = saveBitmapToLocal(bitmap);
                    Account account = ExternalAccountUtil.getAccount(this);
                    if (account != null) {
                        account.setAvatarPath(path);
                        ExternalAccountUtil.saveAccount(this, account);
                        Toast.makeText(this, "头像已保存", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "头像设置失败", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    // ===================== 3. 系统头像裁剪（圆形 + 可拖动） =====================
    private void startAvatarCrop(Uri uri) {
        Intent intent = new Intent("com.android.camera.action.CROP");
        intent.setDataAndType(uri, "image/*");

        // 开启裁剪 + 圆形比例
        intent.putExtra("crop", "true");
        intent.putExtra("aspectX", 1);       // 宽高比 1:1（正圆）
        intent.putExtra("aspectY", 1);
        intent.putExtra("outputX", 300);     // 输出尺寸
        intent.putExtra("outputY", 300);
        intent.putExtra("scale", true);      // 支持缩放拖动
        intent.putExtra("return-data", true);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        startActivityForResult(intent, REQUEST_CROP);
    }

    // ===================== 4. 保存裁剪后的图片 =====================
    private String saveBitmapToLocal(Bitmap bitmap) throws Exception {
        File dir = getExternalFilesDir("avatars");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, "avatar_" + System.currentTimeMillis() + ".jpg");

        FileOutputStream out = new FileOutputStream(file);
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
        out.close();
        return file.getAbsolutePath();
    }





}