package com.utau.recorder

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.view.animation.AlphaAnimation
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.utau.recorder.databinding.ActivityMainBinding
import kotlinx.coroutines.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding
    private var rec: MediaRecorder? = null
    private var sounds = listOf<String>()
    private var idx = 0
    private val saved = mutableMapOf<Int, String>()
    private var isRec = false
    private val dir = File(Environment.getExternalStorageDirectory(), "UTAU_recordings")
    
    // ТВОИ РЕКЛИСТЫ
    private val builtins = mapOf(
        "Minimum CV" to """ka ki ku ke ko
kya kyu kyo
ga gi gu ge go
gya gyu gyo
sa shi su se so
sha shu sho
za ji zu ze zo
ja ju jo
ta chi tsu te to
cha chu cho
da de do
na ni nu ne no
nya nyu nyo
ha hi fu he ho
hya hyu hyo
ba bi bu be bo
bya byu byo
pa pi pu pe po
pya pyu pyo
ma mi mu me mo
mya myu myo
ya yu yo
ra ri ru re ro
rya ryu ryo
wa wo
a i u e o
n""".trimIndent().split("\\s+".toRegex()).filter { it.isNotEmpty() },

        "Standard CV" to """ka ki ku ke ko
kya kyu kye kyo
ga gi gu ge go
gya gyu gye gyo
sa si su se so
sha shi shu she sho
za zi zu ze zo
ja ji ju je jo
ta ti tu te to
cha chi chu che cho
tsa tsi tsu tse tso
da di du de do
na ni nu ne no
nya nyu nye nyo
ha hi hu he ho
hya hyu hye hyo
fa fi fu fe fo
ba bi bu be bo
bya byu bye byo
pa pi pu pe po
pya pyu pye pyo
ma mi mu me mo
mya myu mye myo
ya yu ye yo
ra ri ru re ro
rya ryu rye ryo
wa wi we wo
va vi vu ve vo
a i u e o
n""".trimIndent().split("\\s+".toRegex()).filter { it.isNotEmpty() },

        "VCV" to """ka-ka-ki-ka-ku-ka-N-ka
ki-ki-ku-ki-ke-ki-N-ki
ku-ku-ke-ku-ko-ku-N-ku
ke-ke-ko-ke-ka-ke-N-ke
ko-ko-ka-ko-ki-ko-N-ko
kya-kya-kyu-kya-kye-ki-kya-N-kya
kyu-kyu-kye-kyu-kyo-ki-kyu-N-kyu
kye-kye-kyo-kye-kya-ki-kye-N-kye
kyo-kyo-kya-kyo-kyu-ki-kyo-N-kyo
ga-ga-gi-ga-gu-ga-N-ga
gi-gi-gu-gi-ge-gi-N-gi
gu-gu-ge-gu-go-gu-N-gu
ge-ge-go-ge-ga-ge-N-ge
go-go-ga-go-gi-go-N-go
gya-gya-gyu-gya-gye-gi-gya-N-gya
gyu-gyu-gye-gyu-gyo-gi-gyu-N-gyu
gye-gye-gyo-gye-gya-gi-gye-N-gye
gyo-gyo-gya-gyo-gyu-gi-gyo-N-gyo
sa-sa-si-sa-su-sa-N-sa
si-si-su-si-se-si-N-si
su-su-se-su-so-su-N-su
se-se-so-se-sa-se-N-se
so-so-sa-so-si-so-N-so
sha-sha-shi-sha-shu-sha-N-sha
shi-shi-shu-shi-she-shi-N-shi
shu-shu-she-shu-sho-shu-N-shu
she-she-sho-she-sha-she-N-she
sho-sho-sha-sho-shi-sho-N-sho
za-za-zi-za-zu-za-N-za
zi-zi-zu-zi-ze-zi-N-zi
zu-zu-ze-zu-zo-zu-N-zu
ze-ze-zo-ze-za-ze-N-ze
zo-zo-za-zo-zi-zo-N-zo
ja-ja-ji-ja-ju-ja-N-ja
ji-ji-ju-ji-je-ji-N-ji
ju-ju-je-ju-jo-ju-N-ju
je-je-jo-je-ja-je-N-je
jo-jo-ja-jo-ji-jo-N-jo
ta-ta-ti-ta-tu-ta-N-ta
ti-ti-tu-ti-te-ti-N-ti
tu-tu-te-tu-to-tu-N-tu
te-te-to-te-ta-te-N-te
to-to-ta-to-ti-to-N-to
cha-cha-chi-cha-chu-cha-N-cha
chi-chi-chu-chi-che-chi-N-chi
chu-chu-che-chu-cho-chu-N-chu
che-che-cho-che-cha-che-N-che
cho-cho-cha-cho-chi-cho-N-cho
tsa-tsa-tsi-tsa-tsu-tsa-N-tsa
tsi-tsi-tsu-tsi-tse-tsi-N-tsi
tsu-tsu-tse-tsu-tso-tsu-N-tsu
tse-tse-tso-tse-tsa-tse-N-tse
tso-tso-tsa-tso-tsi-tso-N-tso
da-da-di-da-du-da-N-da
di-di-du-di-de-di-N-di
du-du-de-du-do-du-N-du
de-de-do-de-da-de-N-de
do-do-da-do-di-do-N-do
na-na-ni-na-nu-na-N-na
ni-ni-nu-ni-ne-ni-N-ni
nu-nu-ne-nu-no-nu-N-nu
ne-ne-no-ne-na-ne-N-ne
no-no-na-no-ni-no-N-no
nya-nya-nyu-nya-nye-ni-nya-N-nya
nyu-nyu-nye-nyu-nyo-ni-nyu-N-nyu
nye-nye-nyo-nye-nya-ni-nye-N-nye
nyo-nyo-nya-nyo-nyu-ni-nyo-N-nyo
ha-ha-hi-ha-hu-ha-N-ha
hi-hi-hu-hi-he-hi-N-hi
hu-hu-he-hu-ho-hu-N-hu
he-he-ho-he-ha-he-N-he
ho-ho-ha-ho-hi-ho-N-ho
hya-hya-hyu-hya-hye-hi-hya-N-hya
hyu-hyu-hye-hyu-hyo-hi-hyu-N-hyu
hye-hye-hyo-hye-hya-hi-hye-N-hye
hyo-hyo-hya-hyo-hyu-hi-hyo-N-hyo
fa-fa-fi-fa-fu-fa-N-fa
fi-fi-fu-fi-fe-fi-N-fi
fu-fu-fe-fu-fo-fu-N-fu
fe-fe-fo-fe-fa-fe-N-fe
fo-fo-fa-fo-fi-fo-N-fo
ba-ba-bi-ba-bu-ba-N-ba
bi-bi-bu-bi-be-bi-N-bi
bu-bu-be-bu-bo-bu-N-bu
be-be-bo-be-ba-be-N-be
bo-bo-ba-bo-bi-bo-N-bo
bya-bya-byu-bya-bye-bi-bya-N-bya
byu-byu-bye-byu-byo-bi-byu-N-byu
bye-bye-byo-bye-bya-bi-bye-N-bye
byo-byo-bya-byo-byu-bi-byo-N-byo
pa-pa-pi-pa-pu-pa-N-pa
pi-pi-pu-pi-pe-pi-N-pi
pu-pu-pe-pu-po-pu-N-pu
pe-pe-po-pe-pa-pe-N-pe
po-po-pa-po-pi-po-N-po
pya-pya-pyu-pya-pye-pi-pya-N-pya
pyu-pyu-pye-pyu-pyo-pi-pyu-N-pyu
pye-pye-pyo-pye-pya-pi-pye-N-pye
pyo-pyo-pya-pyo-pyu-pi-pyo-N-pyo
ma-ma-mi-ma-mu-ma-N-ma
mi-mi-mu-mi-me-mi-N-mi
mu-mu-me-mu-mo-mu-N-mu
me-me-mo-me-ma-me-N-me
mo-mo-ma-mo-mi-mo-N-mo
mya-mya-myu-mya-mye-mi-mya-N-mya
myu-myu-mye-myu-myo-mi-myu-N-myu
mye-mye-myo-mye-mya-mi-mye-N-mye
myo-myo-mya-myo-myu-mi-myo-N-myo
ya-ya-yu-ya-ye-i-ya-N-ya
yu-yu-ye-yu-yo-i-yu-N-yu
ye-ye-yo-ye-ya-i-ye-N-ye
yo-yo-ya-yo-yu-i-yo-N-yo
ra-ra-ri-ra-ru-ra-N-ra
ri-ri-ru-ri-re-ri-N-ri
ru-ru-re-ru-ro-ru-N-ru
re-re-ro-re-ra-re-N-re
ro-ro-ra-ro-ri-ro-N-ro
rya-rya-ryu-rya-rye-ri-rya-N-rya
ryu-ryu-rye-ryu-ryo-ri-ryu-N-ryu
rye-rye-ryo-rye-rya-ri-rye-N-rye
ryo-ryo-rya-ryo-ryu-ri-ryo-N-ryo
wa-wa-wi-wa-we-u-wa-N-wa
wi-wi-we-wi-wo-u-wi-N-wi
we-we-wo-we-wa-u-we-N-we
wo-wo-wa-wo-wi-u-wo-N-wo
va-va-vi-va-vu-va-N-va
vi-vi-vu-vi-ve-vi-N-vi
vu-vu-ve-vu-vo-vu-N-vu
ve-ve-vo-ve-va-ve-N-ve
vo-vo-va-vo-vi-vo-N-vo
a-a-i-a-u-a-e
i-i-u-i-e-i-o
u-u-e-u-o-u-n
e-e-o-e-n-e-a
o-o-n-o-a-o-i
n-n-a-n-i-n-u""".trimIndent().lines().filter { it.isNotEmpty() },

        "CVVC" to """ka-ki-ku-ke-ko-ka-N-ka
kya-kyu-kye-kyo-kya
ga-gi-gu-ge-go-ga-N-ga
gya-gyu-gye-gyo-gya
sa-si-su-se-so-sa-N-sa
sha-shi-shu-she-sho-sha-N-shi
za-zi-zu-ze-zo-za-N-za
ja-ji-ju-je-jo-ja-N-ji
ta-ti-tu-te-to-ta-N-ta
cha-chi-chu-che-cho-cha-N-chi
tsa-tsi-tsu-tse-tso-tsa-N-tsu
da-di-du-de-do-da-N-da
na-ni-nu-ne-no-na-N-na
nya-nyu-nye-nyo-nya
ha-hi-hu-he-ho-ha-N-ha
hya-hyu-hye-hyo-hya
fa-fi-fu-fe-fo-fa-N-fu
ba-bi-bu-be-bo-ba-N-ba
bya-byu-bye-byo-bya
pa-pi-pu-pe-po-pa-N-pa
pya-pyu-pye-pyo-pya
ma-mi-mu-me-mo-ma-N-ma
mya-myu-mye-myo-mya
ya-yu-ye-yo-ya-i-ya-N-ya
ra-ri-ru-re-ro-ra-N-ra
rya-ryu-rye-ryo-rya
wa-wi-we-wo-wa-u-wa-N-wa
va-vi-vu-ve-vo-va-N-vu
a-a-i-a-u-a-e
i-i-u-i-e-i-o
u-u-e-u-o-u-n
e-e-o-e-n-e-a
o-o-n-o-a-o-i
n-n-a-n-i-n-u""".trimIndent().lines().filter { it.isNotEmpty() }
    )

    private val permLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { p ->
        if (!p.values.all { it }) Toast.makeText(this, "Microphone permission required!", Toast.LENGTH_LONG).show()
    }
    
    private val importLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            try {
                val content = contentResolver.openInputStream(it)?.bufferedReader()?.readText() ?: ""
                val newSounds = content.lines()
                    .map { line -> line.trim() }
                    .filter { line -> line.isNotEmpty() && !line.startsWith("#") && !line.startsWith(";") }
                
                if (newSounds.isNotEmpty()) {
                    sounds = newSounds
                    idx = 0
                    updateUI()
                    Toast.makeText(this, "Imported ${sounds.size} sounds!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "File is empty or invalid", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error importing: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)
        
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            permLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE))
            
        dir.mkdirs()
        setupUI()
        loadProgress()
        updateUI()
    }

    private fun setupUI() {
        b.spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, builtins.keys.toList() + "Import Custom...")
        b.spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: android.widget.AdapterView<*>, v: View?, pos: Int, id: Long) {
                if (pos < builtins.size) {
                    sounds = builtins.values.elementAt(pos)
                } else {
                    importLauncher.launch("text/plain")
                    b.spinner.setSelection(0)
                    return
                }
                idx = 0; updateUI()
            }
            override fun onNothingSelected(p: android.widget.AdapterView<*>) {}
        }
        
        b.btnRec.setOnClickListener { startRec() }
        b.btnStop.setOnClickListener { stopRec() }
        b.btnPrev.setOnClickListener { if (idx > 0) { idx--; updateUI() } }
        b.btnNext.setOnClickListener { if (idx < sounds.size - 1) { idx++; updateUI() } }
        b.btnUndo.setOnClickListener { undo() }
        b.btnOto.setOnClickListener { genOto() }
        b.btnFiles.setOnClickListener { saveVBFiles() }
        b.btnImport.setOnClickListener { importLauncher.launch("text/plain") }
        
        b.rv.layoutManager = LinearLayoutManager(this)
        
        val anim = AlphaAnimation(1f, 0f).apply { duration = 500; repeatCount = AlphaAnimation.INFINITE; repeatMode = AlphaAnimation.REVERSE }
        b.metronom.startAnimation(anim)
        b.metronom.alpha = 0f
    }

    private fun startRec() {
        if (isRec || sounds.isEmpty()) return
        val name = "${sounds[idx]}_${SimpleDateFormat("HHmmss", Locale.US).format(Date())}.wav"
        val f = File(dir, name)
        try {
            rec = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.WAVE)
                setAudioEncoder(MediaRecorder.AudioEncoder.PCM_16BIT)
                setAudioSamplingRate(44100); setAudioEncodingBitRate(16)
                setOutputFile(f.absolutePath); prepare(); start()
            }
            isRec = true; b.metronom.alpha = 1f; b.btnRec.isEnabled = false; b.btnStop.isEnabled = true
            saved[idx] = name; refreshList(); saveProg()
        } catch (e: Exception) { Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show() }
    }

    private fun stopRec() {
        if (!isRec) return
        try { rec?.stop(); rec?.release() } catch (_: Exception) {}
        isRec = false; b.metronom.alpha = 0f; b.btnRec.isEnabled = true; b.btnStop.isEnabled = false
        Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show()
        if (idx < sounds.size - 1) { idx++; updateUI() }
    }

    private fun undo() {
        if (saved.isEmpty()) { Toast.makeText(this, "Nothing to undo", Toast.LENGTH_SHORT).show(); return }
        val last = saved.keys.maxOrNull() ?: return
        File(dir, saved.remove(last) ?: "").delete()
        if (last == idx && idx > 0) idx--
        updateUI()
    }

    private fun genOto() {
        CoroutineScope(Dispatchers.IO).launch {
            val lines = saved.mapNotNull { (i, fn) ->
                val f = File(dir, fn)
                val p = analyzeWav(f) ?: return@mapNotNull null
                "$fn offset=${p.off} consonant=${p.con} cutoff=${p.cut} preutterance=${p.pre} overlap=${p.ovl}"
            }.joinToString("\n")
            File(dir, "oto.ini").writeText(lines)
            withContext(Dispatchers.Main) { Toast.makeText(this@MainActivity, "OTO.ini generated!", Toast.LENGTH_LONG).show() }
        }
    }

    private fun saveVBFiles() {
        val et = android.widget.EditText(this).apply { hint = "Character Name\nAuthor\nDescription"; setTextMode(android.widget.TextView.BufferType.EDITABLE) }
        androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Voicebank Info").setView(et)
            .setPositiveButton("Save") { _, _ ->
                val parts = et.text.toString().split("\n")
                File(dir, "character.txt").writeText("${parts.getOrElse(0) { "" }}\n${parts.getOrElse(1) { "" }}")
                File(dir, "readme.txt").writeText(parts.getOrElse(2) { "" })
                File(dir, "oto.ini").createNewFile()
                Toast.makeText(this, "Files saved to UTAU_recordings!", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun updateUI() {
        if (sounds.isEmpty() || idx >= sounds.size) { b.tvSound.text = "--"; b.tvCount.text = "0/0"; return }
        b.tvSound.text = sounds[idx]; b.tvKana.text = getKana(sounds[idx])
        b.tvCount.text = "${idx + 1}/${sounds.size}"; refreshList(); saveProg()
    }

    private fun refreshList() { b.rv.adapter = Adapter(sounds, saved, idx) }

    private fun saveProg() {
        getSharedPreferences("p", MODE_PRIVATE).edit()
            .putInt("i", idx).putStringSet("s", saved.keys.map { it.toString() }.toSet()).apply()
    }

    private fun loadProgress() {
        val p = getSharedPreferences("p", MODE_PRIVATE)
        idx = p.getInt("i", 0)
        dir.listFiles()?.filter { it.extension == "wav" }?.forEach { f ->
            val base = f.nameWithoutExtension.substringBeforeLast("_")
            val i = sounds.indexOfFirst { it.equals(base, ignoreCase = true) }
            if (i >= 0) saved[i] = f.name
        }
    }

    data class P(val off: Int, val con: Int, val cut: Int, val pre: Int, val ovl: Int)
    
    private fun analyzeWav(f: File): P? {
        if (!f.exists() || f.length() < 44) return null
        val bytes = f.readBytes(); val samps = mutableListOf<Short>()
        var i = 44; while (i + 1 < bytes.size) { samps.add(((bytes[i+1].toInt() shl 8) or (bytes[i].toInt() and 0xFF)).toShort()); i += 2 }
        if (samps.isEmpty()) return null
        
        val thr = samps.take(1000).map { abs(it.toInt()) }.average().toFloat().coerceAtLeast(50f) * 3
        var st = 0; for (j in samps.indices) if (abs(samps[j].toInt()) > thr) { st = (j - 220).coerceAtLeast(0); break }
        var en = samps.lastIndex; for (j in samps.lastIndex downTo 0) if (abs(samps[j].toInt()) > thr) { en = (j + 220).coerceAtMost(samps.lastIndex); break }
        
        val dur = ((en - st) / 44.1).toInt()
        val con = dur.coerceIn(10, 150) / 4
        return P(st, (con * 44.1).toInt(), ((dur - con) * 44.1).toInt(), (con * 44.1).toInt(), (con * 44.1 / 2).toInt().coerceAtMost(20 * 44.1).toInt())
    }

    private fun getKana(r: String): String = mapOf("ka" to "か","ki" to "き","ku" to "く","ke" to "け","ko" to "こ",
        "ga" to "が","gi" to "ぎ","gu" to "ぐ","ge" to "げ","go" to "ご",
        "sa" to "さ","shi" to "し","su" to "す","se" to "せ","so" to "そ",
        "za" to "ざ","ji" to "じ","zu" to "ず","ze" to "ぜ","zo" to "ぞ",
        "ta" to "た","chi" to "ち","tsu" to "つ","te" to "て","to" to "と",
        "na" to "な","ni" to "に","nu" to "ぬ","ne" to "ね","no" to "の",
        "ha" to "は","hi" to "ひ","fu" to "ふ","he" to "へ","ho" to "ほ",
        "ba" to "ば","bi" to "び","bu" to "ぶ","be" to "べ","bo" to "ぼ",
        "pa" to "ぱ","pi" to "ぴ","pu" to "ぷ","pe" to "ぺ","po" to "ぽ",
        "ma" to "ま","mi" to "み","mu" to "む","me" to "め","mo" to "も",
        "ya" to "や","yu" to "ゆ","yo" to "よ",
        "ra" to "ら","ri" to "り","ru" to "る","re" to "れ","ro" to "ろ",
        "wa" to "わ","wo" to "を","n" to "ん",
        "kya" to "きゃ","kyu" to "きゅ","kyo" to "きょ",
        "gya" to "ぎゃ","gyu" to "ぎゅ","gyo" to "ぎょ",
        "sha" to "しゃ","shu" to "しゅ","sho" to "しょ",
        "ja" to "じゃ","ju" to "じゅ","jo" to "じょ",
        "cha" to "ちゃ","chu" to "ちゅ","cho" to "ちょ",
        "nya" to "にゃ","nyu" to "にゅ","nyo" to "にょ",
        "hya" to "ひゃ","hyu" to "ひゅ","hyo" to "ひょ",
        "bya" to "びゃ","byu" to "びゅ","byo" to "びょ",
        "pya" to "ぴゃ","pyu" to "ぴゅ","pyo" to "ぴょ",
        "mya" to "みゃ","myu" to "みゅ","myo" to "みょ",
        "rya" to "りゃ","ryu" to "りゅ","ryo" to "りょ"
    ).getOrDefault(r.lowercase().substringBefore("-").substringBefore("_"), "(?)")

    override fun onDestroy() { super.onDestroy(); rec?.release() }
}

class Adapter(private val list: List<String>, private val saved: Map<Int, String>, private val cur: Int) : RecyclerView.Adapter<Adapter.VH>() {
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val i: android.widget.TextView = v.findViewById(R.id.tvIdx)
        val n: android.widget.TextView = v.findViewById(R.id.tvName)
        val s: android.widget.TextView = v.findViewById(R.id.tvStatus)
    }
    override fun onCreateViewHolder(p: android.view.ViewGroup, t: Int) = VH(android.view.LayoutInflater.from(p.context).inflate(R.layout.item_recording, p, false))
    override fun onBindViewHolder(h: VH, pos: Int) {
        h.i.text = "${pos+1}"; h.n.text = list[pos]; h.s.text = if (saved.containsKey(pos)) "✓" else "○"
        h.itemView.setBackgroundColor(if (pos == cur) 0xFF1A237E.toInt() else if (saved.containsKey(pos)) 0xFF1B5E20.toInt() else 0)
    }
    override fun getItemCount() = list.size
}
