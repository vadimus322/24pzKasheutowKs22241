package com.example.a24pzkasheutowks22241;

import android.annotation.TargetApi;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    private SoundPool mSoundPool;
    private AssetManager mAssetManager;
    private int mFishSound, mLlamaSound;
    private AudioManager mAudioManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAudioManager = (AudioManager) getSystemService(AUDIO_SERVICE);

        // Создаем SoundPool
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            createOldSoundPool();
        } else {
            createNewSoundPool();
        }

        mAssetManager = getAssets();

        // Загружаем звуки
        mFishSound = loadSound("fish.ogg");
        mLlamaSound = loadSound("llama.ogg");

        // Находим кнопки
        ImageButton fishButton = findViewById(R.id.imageButtonFish);
        ImageButton llamaButton = findViewById(R.id.imageButtonLlama);

        View.OnClickListener clickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (v.getId() == R.id.imageButtonFish) {
                    playSound(mFishSound);
                } else if (v.getId() == R.id.imageButtonLlama) {
                    playSound(mLlamaSound);
                }
            }
        };

        fishButton.setOnClickListener(clickListener);
        llamaButton.setOnClickListener(clickListener);
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    private void createNewSoundPool() {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        mSoundPool = new SoundPool.Builder()
                .setAudioAttributes(attributes)
                .setMaxStreams(3)
                .build();
    }

    @SuppressWarnings("deprecation")
    private void createOldSoundPool() {
        mSoundPool = new SoundPool(3, AudioManager.STREAM_MUSIC, 0);
    }

    private int loadSound(String fileName) {
        try {
            AssetFileDescriptor afd = mAssetManager.openFd(fileName);
            return mSoundPool.load(afd, 1);
        } catch (IOException e) {
            Toast.makeText(this, "Ошибка загрузки: " + fileName, Toast.LENGTH_SHORT).show();
            return -1;
        }
    }

    private void playSound(int sound) {
        if (sound > 0 && mSoundPool != null) {
            // Увеличиваем громкость
            int maxVolume = mAudioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            mAudioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0);

            // Воспроизводим звук
            mSoundPool.play(sound, 1.0f, 1.0f, 1, 0, 1.0f);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mSoundPool != null) {
            mSoundPool.release();
            mSoundPool = null;
        }
    }
}