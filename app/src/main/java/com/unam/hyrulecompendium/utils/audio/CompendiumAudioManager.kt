package com.unam.hyrulecompendium.utils.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.annotation.RawRes
import com.unam.hyrulecompendium.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Controlador de audio local con SoundPool para efectos de interfaz y MediaPlayer para musica de fondo
class CompendiumAudioManager(context: Context) {

    private val appContext = context.applicationContext

    private var soundPool: SoundPool? = null
    private var loginSuccessSoundId: Int = 0
    private var loginErrorSoundId: Int = 0
    private var selectSoundId: Int = 0
    private val loadedSounds = mutableSetOf<Int>()

    private var loginBgmPlayer: MediaPlayer? = null
    private var mainBgmPlayer: MediaPlayer? = null
    private var isLoginScreenActive: Boolean = false
    private var isMainInterfaceActive: Boolean = false
    private var isAppInBackground: Boolean = false
    private var resumeLoginBgmOnForeground: Boolean = false
    private var resumeMainBgmOnForeground: Boolean = false

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attributes)
            .build().apply {
                setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0) {
                        loadedSounds.add(sampleId)
                    }
                }
                loginSuccessSoundId = loadSafe(this, R.raw.sfx_login_success)
                loginErrorSoundId = loadSafe(this, R.raw.sfx_login_error)
                selectSoundId = loadSafe(this, R.raw.sfx_select)
            }
    }

    private fun loadSafe(pool: SoundPool, @RawRes resId: Int): Int {
        return runCatching { pool.load(appContext, resId, 1) }.getOrDefault(0)
    }

    fun toggleMute() {
        val nextMuted = !_isMuted.value
        _isMuted.value = nextMuted
        if (nextMuted) {
            stopLoginBackgroundMusic(markInactive = false)
            stopMainBackgroundMusic(markInactive = false)
        } else {
            if (isLoginScreenActive) {
                startLoginBackgroundMusic()
            } else if (isMainInterfaceActive) {
                startMainBackgroundMusic()
            }
        }
    }

    // Inicia la musica de fondo en bucle en la pantalla de login
    fun startLoginBackgroundMusic() {
        isLoginScreenActive = true
        if (_isMuted.value || isAppInBackground) return
        val existing = loginBgmPlayer
        if (existing != null) {
            runCatching {
                if (!existing.isPlaying) {
                    existing.start()
                }
            }
            return
        }
        val player = runCatching {
            MediaPlayer.create(appContext, R.raw.bgm_login)
        }.getOrNull() ?: return

        loginBgmPlayer = player
        runCatching {
            player.isLooping = true
            player.setVolume(0.45f, 0.45f)
            player.start()
        }.onFailure {
            stopLoginBackgroundMusic(markInactive = false)
        }
    }

    // Detiene y libera el reproductor de musica del login
    fun stopLoginBackgroundMusic(markInactive: Boolean = true) {
        if (markInactive) {
            isLoginScreenActive = false
            resumeLoginBgmOnForeground = false
        }
        loginBgmPlayer?.let { player ->
            runCatching {
                if (player.isPlaying) {
                    player.stop()
                }
            }
            runCatching { player.reset() }
            runCatching { player.release() }
        }
        loginBgmPlayer = null
    }

    // Inicia la musica de fondo en bucle dentro de las pantallas principales
    fun startMainBackgroundMusic() {
        isMainInterfaceActive = true
        if (_isMuted.value || isAppInBackground) return
        val existing = mainBgmPlayer
        if (existing != null) {
            runCatching {
                if (!existing.isPlaying) {
                    existing.start()
                }
            }
            return
        }

        val player = runCatching {
            MediaPlayer.create(appContext, R.raw.bgm_main)
        }.getOrNull() ?: return

        mainBgmPlayer = player
        runCatching {
            player.isLooping = true
            player.setVolume(0.32f, 0.32f)
            player.start()
        }.onFailure {
            stopMainBackgroundMusic(markInactive = false)
        }
    }

    // Detiene y libera el reproductor de musica principal
    fun stopMainBackgroundMusic(markInactive: Boolean = true) {
        if (markInactive) {
            isMainInterfaceActive = false
            resumeMainBgmOnForeground = false
        }
        mainBgmPlayer?.let { player ->
            runCatching {
                if (player.isPlaying) {
                    player.stop()
                }
            }
            runCatching { player.reset() }
            runCatching { player.release() }
        }
        mainBgmPlayer = null
    }

    // Pausa el audio activo cuando la app pasa a segundo plano
    fun onAppBackgrounded() {
        if (isAppInBackground) return
        isAppInBackground = true

        loginBgmPlayer?.let { player ->
            runCatching {
                if (player.isPlaying) {
                    player.pause()
                    resumeLoginBgmOnForeground = true
                }
            }
        }

        mainBgmPlayer?.let { player ->
            runCatching {
                if (player.isPlaying) {
                    player.pause()
                    resumeMainBgmOnForeground = true
                }
            }
        }

        soundPool?.autoPause()
    }

    // Reanuda el audio previo al regresar la app a primer plano
    fun onAppForegrounded() {
        if (!isAppInBackground) return
        isAppInBackground = false
        soundPool?.autoResume()

        val shouldResumeMain = resumeMainBgmOnForeground
        val shouldResumeLogin = resumeLoginBgmOnForeground

        resumeMainBgmOnForeground = false
        resumeLoginBgmOnForeground = false

        if (_isMuted.value) return

        if (shouldResumeMain && isMainInterfaceActive) {
            startMainBackgroundMusic()
        } else if (shouldResumeLogin && isLoginScreenActive) {
            startLoginBackgroundMusic()
        }
    }

    fun playLoginSuccessSound() {
        playSfx(loginSuccessSoundId, volume = 0.9f)
    }

    fun playLoginErrorSound() {
        playSfx(loginErrorSoundId, volume = 0.85f)
    }

    fun playSelectSound() {
        playSfx(selectSoundId, volume = 0.75f)
    }

    private fun playSfx(soundId: Int, volume: Float) {
        if (_isMuted.value || isAppInBackground || soundId == 0) return
        val pool = soundPool ?: return
        if (loadedSounds.contains(soundId)) {
            pool.play(soundId, volume, volume, 1, 0, 1.0f)
        }
    }

    // Libera MediaPlayer y SoundPool al cerrar el ViewModel
    fun releaseAll() {
        stopLoginBackgroundMusic()
        stopMainBackgroundMusic()
        soundPool?.release()
        soundPool = null
        loadedSounds.clear()
    }
}
