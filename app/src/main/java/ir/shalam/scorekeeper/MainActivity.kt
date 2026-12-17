name: Build APK v2

on:
  push:
    branches: [ main ]
  workflow_dispatch:

permissions:
  contents: write

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Remove broken old build.yml
        run: |
          rm -f .github/workflows/build.yml
          git config user.email "action@github.com"
          git config user.name "GitHub Action"
          git add -A .github/workflows/ || true
          git commit -m "Remove broken build.yml [skip ci]" || true
          git push || true

      - name: Setup Android SDK
        uses: android-actions/setup-android@v3

      - name: Setup JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Setup Gradle
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.5'

      - name: Install Android Platform 34
        run: |
          yes | sdkmanager --licenses || true
          sdkmanager "platforms;android-34" "build-tools;34.0.0" || true

      - name: Create all project files
        run: |
          mkdir -p app/src/main/java/ir/shalam/scorekeeper
          mkdir -p app/src/main/res/values
          mkdir -p app/src/main/res/drawable
          mkdir -p app/src/main/res/layout
          echo "sdk.dir=$ANDROID_HOME" > local.properties

          cat > settings.gradle.kts << 'EOF'
          pluginManagement {
              repositories {
                  google()
                  mavenCentral()
                  gradlePluginPortal()
              }
          }
          dependencyResolutionManagement {
              repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
              repositories {
                  google()
                  mavenCentral()
              }
          }
          rootProject.name = "ShalamScore"
          include(":app")
          EOF

          cat > build.gradle.kts << 'EOF'
          plugins {
              id("com.android.application") version "8.2.0" apply false
              id("org.jetbrains.kotlin.android") version "1.9.20" apply false
          }
          EOF

          cat > gradle.properties << 'EOF'
          org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
          android.useAndroidX=true
          android.enableJetifier=true
          kotlin.code.style=official
          EOF

          cat > app/proguard-rules.pro << 'EOF'
          # empty
          EOF

          cat > app/build.gradle.kts << 'EOF'
          plugins {
              id("com.android.application")
              id("org.jetbrains.kotlin.android")
          }
          android {
              namespace = "ir.shalam.scorekeeper"
              compileSdk = 34
              buildToolsVersion = "34.0.0"
              defaultConfig {
                  applicationId = "ir.shalam.scorekeeper"
                  minSdk = 21
                  targetSdk = 34
                  versionCode = 1
                  versionName = "1.0"
              }
              buildTypes {
                  release {
                      isMinifyEnabled = true
                      isShrinkResources = true
                      proguardFiles(
                          getDefaultProguardFile("proguard-android-optimize.txt"),
                          "proguard-rules.pro"
                      )
                  }
              }
              compileOptions {
                  sourceCompatibility = JavaVersion.VERSION_17
                  targetCompatibility = JavaVersion.VERSION_17
              }
              kotlinOptions { jvmTarget = "17" }
          }
          dependencies {
          }
          EOF

          cat > app/src/main/AndroidManifest.xml << 'EOF'
          <?xml version="1.0" encoding="utf-8"?>
          <manifest xmlns:android="http://schemas.android.com/apk/res/android">
              <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28" />
              <application android:allowBackup="true" android:forceRtl="true" android:icon="@drawable/ic_launcher" android:label="@string/app_name" android:supportsRtl="true" android:theme="@android:style/Theme.Material.Light.DarkActionBar">
                  <activity android:name=".MainActivity" android:exported="true">
                      <intent-filter>
                          <action android:name="android.intent.action.MAIN" />
                          <category android:name="android.intent.category.LAUNCHER" />
                      </intent-filter>
                  </activity>
              </application>
          </manifest>
          EOF

          cat > app/src/main/res/values/strings.xml << 'EOF'
          <resources>
              <string name="app_name">شلم</string>
          </resources>
          EOF

          cat > app/src/main/res/drawable/ic_launcher.xml << 'EOF'
          <vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="48dp" android:height="48dp" android:viewportWidth="48" android:viewportHeight="48">
              <path android:fillColor="#2E7D32" android:pathData="M0,0h48v48h-48z" />
              <path android:fillColor="#FFFFFF" android:pathData="M12,18h24v4h-24zM12,26h24v4h-24z" />
              <path android:fillColor="#FFFFFF" android:pathData="M22,14h4v20h-4z" />
          </vector>
          EOF

          cat > app/src/main/res/layout/activity_main.xml << 'EOF'
          <?xml version="1.0" encoding="utf-8"?>
          <ScrollView xmlns:android="http://schemas.android.com/apk/res/android" android:layout_width="match_parent" android:layout_height="match_parent" android:fillViewport="true" android:padding="10dp">
              <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="vertical">
                  <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:gravity="center_vertical" android:orientation="horizontal">
                      <TextView android:id="@+id/tvTarget" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:text="سقف: 1600" android:textSize="13sp" />
                      <Button android:id="@+id/btnSetup" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="تنظیمات" android:textSize="12sp" />
                  </LinearLayout>
                  <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:orientation="horizontal">
                      <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:gravity="center" android:orientation="vertical">
                          <TextView android:id="@+id/tvTeamALabel" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="تیم A" android:textSize="14sp" />
                          <TextView android:id="@+id/tvScoreA" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="0" android:textSize="36sp" android:textStyle="bold" />
                      </LinearLayout>
                      <LinearLayout android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:gravity="center" android:orientation="vertical">
                          <TextView android:id="@+id/tvTeamBLabel" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="تیم B" android:textSize="14sp" />
                          <TextView android:id="@+id/tvScoreB" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="0" android:textSize="36sp" android:textStyle="bold" />
                      </LinearLayout>
                  </LinearLayout>
                  <TextView android:id="@+id/tvDiff" android:layout_width="match_parent" android:layout_height="wrap_content" android:gravity="center" android:textSize="15sp" />
                  <ir.shalam.scorekeeper.TurnCircleView android:id="@+id/turnCircle" android:layout_width="match_parent" android:layout_height="230dp" android:layout_marginTop="8dp" />
                  <View android:layout_width="match_parent" android:layout_height="1dp" android:layout_marginTop="6dp" android:background="#CCCCCC" />
                  <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="8dp" android:text="ثبت دور جدید" android:textSize="15sp" android:textStyle="bold" />
                  <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="خوانده کی بود؟" android:textSize="13sp" />
                  <RadioGroup android:id="@+id/rgReader" android:layout_width="match_parent" android:layout_height="wrap_content" android:orientation="horizontal">
                      <RadioButton android:id="@+id/rbReader0" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:text="نفر ۱" android:textSize="12sp" />
                      <RadioButton android:id="@+id/rbReader1" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:text="نفر ۲" android:textSize="12sp" />
                      <RadioButton android:id="@+id/rbReader2" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:text="نفر ۳" android:textSize="12sp" />
                      <RadioButton android:id="@+id/rbReader3" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:text="نفر ۴" android:textSize="12sp" />
                  </RadioGroup>
                  <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:gravity="center_vertical" android:orientation="horizontal">
                      <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="اعلام: " android:textSize="13sp" />
                      <Spinner android:id="@+id/spinnerBid" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" />
                  </LinearLayout>
                  <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:gravity="center_vertical" android:orientation="horizontal">
                      <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="گرفت: " android:textSize="13sp" />
                      <EditText android:id="@+id/etScore" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:gravity="center" android:hint="۰ تا ۲۰۰" android:inputType="number" />
                  </LinearLayout>
                  <Button android:id="@+id/btnAdd" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:text="ثبت دور" />
                  <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:orientation="horizontal">
                      <Button android:id="@+id/btnUndo" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:text="بازگشت" />
                      <Button android:id="@+id/btnReset" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:layout_marginStart="6dp" android:text="شروع مجدد" />
                  </LinearLayout>
                  <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:orientation="horizontal">
                      <Button android:id="@+id/btnSaveGallery" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:text="💾 ذخیره" />
                      <Button android:id="@+id/btnShowGallery" android:layout_width="0dp" android:layout_height="wrap_content" android:layout_weight="1" android:layout_marginStart="6dp" android:text="🗂 گالری" />
                  </LinearLayout>
                  <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="14dp" android:text="تاریخچه" android:textSize="15sp" android:textStyle="bold" />
                  <LinearLayout android:id="@+id/llHistory" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:orientation="vertical" />
                  <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:layout_marginTop="14dp" android:text="آمار خواندن و یاسا" android:textSize="15sp" android:textStyle="bold" />
                  <LinearLayout android:id="@+id/llStats" android:layout_width="match_parent" android:layout_height="wrap_content" android:layout_marginTop="4dp" android:orientation="vertical" />
              </LinearLayout>
          </ScrollView>
          EOF

          cat > app/src/main/java/ir/shalam/scorekeeper/MainActivity.kt << 'EOF'
          package ir.shalam.scorekeeper

          import android.Manifest
          import android.app.Activity
          import android.app.AlertDialog
          import android.content.ContentValues
          import android.content.Context
          import android.content.pm.PackageManager
          import android.content.res.ColorStateList
          import android.graphics.Canvas
          import android.graphics.Color
          import android.graphics.Paint
          import android.graphics.RectF
          import android.graphics.pdf.PdfDocument
          import android.media.AudioManager
          import android.media.Ringtone
          import android.media.RingtoneManager
          import android.media.ToneGenerator
          import android.os.Build
          import android.os.Bundle
          import android.os.Environment
          import android.os.Handler
          import android.os.Looper
          import android.provider.MediaStore
          import android.text.InputType
          import android.text.Layout
          import android.text.StaticLayout
          import android.text.TextDirectionHeuristics
          import android.util.AttributeSet
          import android.view.View
          import android.widget.*
          import org.json.JSONArray
          import org.json.JSONObject
          import java.io.ByteArrayOutputStream
          import java.io.File
          import java.util.Calendar
          import kotlin.math.abs

          class MainActivity : Activity() {
              data class BidOption(val display: String, val value: Int, val kind: String)
              data class Round(val readerIndex: Int, val readerTeam: String, val announced: Int, val kind: String, val taken: Int, val joker: Boolean)
              data class RoundResult(val deltaA: Int, val deltaB: Int, val note: String, val isYasa: Boolean, val isShalam: Boolean, val isDouble: Boolean)
              data class PlayerStats(var readCount: Int = 0, var shalamCount: Int = 0, var doubleShalamCount: Int = 0, var yasaCount: Int = 0)
              data class SavedGame(val id: String, val dateText: String, val playerNames: List<String>, val isJokerMode: Boolean, val targetScore: Int, val rounds: List<Round>, val finalA: Int, val finalB: Int, val winner: String?, val pdfFileName: String)

              private val rounds = mutableListOf<Round>()
              private val playerNames = arrayOf("", "", "", "")
              private var nextReaderIndex = 0
              private var isJokerMode = true
              private var targetScore = 1600
              private var winnerAnnounced = false
              private var initialized = false
              private var autoSaveBeforeReset = true
              private var pendingStorageAction: (() -> Unit)? = null
              private var bidOptions: List<BidOption> = emptyList()

              private lateinit var tvTarget: TextView
              private lateinit var tvTeamALabel: TextView
              private lateinit var tvTeamBLabel: TextView
              private lateinit var tvScoreA: TextView
              private lateinit var tvScoreB: TextView
              private lateinit var tvDiff: TextView
              private lateinit var turnCircle: TurnCircleView
              private lateinit var rgReader: RadioGroup
              private lateinit var spinnerBid: Spinner
              private lateinit var etScore: EditText
              private lateinit var llHistory: LinearLayout
              private lateinit var llStats: LinearLayout

              private val prefs by lazy { getSharedPreferences("shalam_v9", MODE_PRIVATE) }
              private val handler = Handler(Looper.getMainLooper())
              private var activeRingtone: Ringtone? = null
              private var toneGen: ToneGenerator? = null

              override fun onCreate(savedInstanceState: Bundle?) {
                  super.onCreate(savedInstanceState)
                  setContentView(R.layout.activity_main)
                  tvTarget = findViewById(R.id.tvTarget)
                  tvTeamALabel = findViewById(R.id.tvTeamALabel)
                  tvTeamBLabel = findViewById(R.id.tvTeamBLabel)
                  tvScoreA = findViewById(R.id.tvScoreA)
                  tvScoreB = findViewById(R.id.tvScoreB)
                  tvDiff = findViewById(R.id.tvDiff)
                  turnCircle = findViewById(R.id.turnCircle)
                  rgReader = findViewById(R.id.rgReader)
                  spinnerBid = findViewById(R.id.spinnerBid)
                  etScore = findViewById(R.id.etScore)
                  llHistory = findViewById(R.id.llHistory)
                  llStats = findViewById(R.id.llStats)
                  load()
                  refreshBidOptions()
                  if (!initialized) showSetupDialog(true) else { syncTurnUI(); refresh() }
                  findViewById<Button>(R.id.btnAdd).setOnClickListener { addRound() }
                  findViewById<Button>(R.id.btnUndo).setOnClickListener { undo() }
                  findViewById<Button>(R.id.btnReset).setOnClickListener { onResetClicked() }
                  findViewById<Button>(R.id.btnSetup).setOnClickListener { showSetupDialog(false) }
                  findViewById<Button>(R.id.btnSaveGallery).setOnClickListener { withStoragePermission { saveCurrentToGallery(true) } }
                  findViewById<Button>(R.id.btnShowGallery).setOnClickListener { showGalleryDialog() }
              }

              override fun onDestroy() { super.onDestroy(); stopSounds() }
              private fun displayName(i: Int): String = displayNameOr(playerNames.toList(), i)
              private fun displayNameOr(names: List<String>, i: Int): String = names.getOrNull(i)?.takeIf { it.isNotBlank() } ?: "نفر ${i + 1}"

              private fun refreshBidOptions() {
                  val list = mutableListOf<BidOption>()
                  val total = if (isJokerMode) 200 else 165
                  var n = 100
                  while (n < total) { list.add(BidOption("$n", n, "normal")); n += 5 }
                  list.add(BidOption(if (isJokerMode) "شلم ۲۰۰ (با جوکر)" else "شلم ۱۶۵ (بدون جوکر)", total, "shalam"))
                  list.add(BidOption(if (isJokerMode) "⚡ دوبل شلم (۸۰۰)" else "⚡ دوبل شلم (۶۶۰)", 2 * total, "double"))
                  bidOptions = list
                  val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, list.map { it.display })
                  adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                  spinnerBid.adapter = adapter
                  etScore.hint = "۰ تا $total"
              }

              private fun showSetupDialog(firstTime: Boolean) {
                  val pad = (16 * resources.displayMetrics.density).toInt()
                  val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, pad, pad, pad) }
                  fun addLabel(text: String) { root.addView(TextView(this).apply { this.text = text; textSize = 13f; setPadding(0, 8, 0, 2) }) }
                  fun addEdit(hint: String, value: String): EditText = EditText(this).apply { this.hint = hint; setText(value); inputType = InputType.TYPE_CLASS_TEXT }.also { root.addView(it) }
                  addLabel("نام بازیکن‌ها (تیم B = نفر ۱ و ۳ | تیم A = نفر ۲ و ۴):")
                  val etP1 = addEdit("۱  (تیم B)", playerNames[0])
                  val etP2 = addEdit("۲  (تیم A)", playerNames[1])
                  val etP3 = addEdit("۳  (تیم B)", playerNames[2])
                  val etP4 = addEdit("۴  (تیم A)", playerNames[3])
                  addLabel("نفر شروع‌کننده:")
                  val rgStart = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
                  for (i in 0..3) rgStart.addView(RadioButton(this).apply { id = 1000 + i; text = "${i + 1}"; textSize = 14f; isChecked = (i == nextReaderIndex) })
                  root.addView(rgStart)
                  addLabel("نوع بازی و سقف امتیاز:")
                  val rgMode = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
                  val rb200 = RadioButton(this).apply { id = 2001; text = "شلم ۲۰۰ تایی (با جوکر) ← سقف ۱۶۰۰"; isChecked = isJokerMode }
                  val rb165 = RadioButton(this).apply { id = 2002; text = "شلم معمولی ۱۶۵ تایی ← سقف ۱۲۰۰"; isChecked = !isJokerMode }
                  rgMode.addView(rb200); rgMode.addView(rb165); root.addView(rgMode)
                  val cbAutoSaveReset = CheckBox(this).apply { text = "قبل از «شروع مجدد»، بازی فعلی در گالری ذخیره شود"; textSize = 13f; isChecked = autoSaveBeforeReset; setPadding(0, 14, 0, 4) }
                  root.addView(cbAutoSaveReset)
                  val scroll = ScrollView(this).apply { addView(root) }
                  val dialog = AlertDialog.Builder(this).setTitle(if (firstTime) "شروع بازی شلم 🎴" else "تنظیمات بازی").setView(scroll).setCancelable(!firstTime).setPositiveButton("تایید و شروع", null).setNegativeButton(if (firstTime) null else "لغو", null).create()
                  dialog.setOnShowListener {
                      dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                          playerNames[0] = etP1.text.toString().trim()
                          playerNames[1] = etP2.text.toString().trim()
                          playerNames[2] = etP3.text.toString().trim()
                          playerNames[3] = etP4.text.toString().trim()
                          nextReaderIndex = when (rgStart.checkedRadioButtonId) { 1000 -> 0; 1001 -> 1; 1002 -> 2; 1003 -> 3; else -> 0 }
                          isJokerMode = rgMode.checkedRadioButtonId == 2001
                          targetScore = if (isJokerMode) 1600 else 1200
                          autoSaveBeforeReset = cbAutoSaveReset.isChecked
                          winnerAnnounced = false; initialized = true
                          refreshBidOptions(); save(); syncTurnUI(); refresh(); dialog.dismiss(); playTurnSound()
                      }
                  }
                  dialog.show()
              }

              private fun teamOfPlayer(index: Int): String = if (index % 2 == 0) "B" else "A"
              private fun syncTurnUI() {
                  turnCircle.updateState(Array(4) { displayName(it) }, nextReaderIndex)
                  val rbs = listOf(findViewById<RadioButton>(R.id.rbReader0), findViewById<RadioButton>(R.id.rbReader1), findViewById<RadioButton>(R.id.rbReader2), findViewById<RadioButton>(R.id.rbReader3))
                  for (i in 0..3) rbs[i].text = displayName(i)
              }
              private fun playTurnSound() { try { if (toneGen == null) toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85); toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 180) } catch (_: Exception) {} }
              private fun playWinAlarm() {
                  stopSounds()
                  try {
                      val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                      val rt = RingtoneManager.getRingtone(applicationContext, uri); rt.play(); activeRingtone = rt; handler.postDelayed({ stopSounds() }, 6000)
                  } catch (_: Exception) { try { toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 100); toneGen?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 2500) } catch (_: Exception) {} }
              }
              private fun stopSounds() { try { activeRingtone?.stop() } catch (_: Exception) {}; activeRingtone = null; try { toneGen?.stopTone() } catch (_: Exception) {}; toneGen = null }

              private fun computeRound(r: Round): RoundResult {
                  val total = if (r.joker) 200 else 165
                  val threshold = if (r.joker) 100 else 80
                  val reader = r.readerTeam
                  val opp = if (reader == "A") "B" else "A"
                  val taken = r.taken
                  val oppTaken = total - taken
                  val announced = r.announced
                  var dA = 0; var dB = 0; val note: String; var isYasa = false; var isShalam = false; var isDouble = false
                  when (r.kind) {
                      "double" -> {
                          isShalam = true; isDouble = true; val value = 2 * announced
                          when {
                              taken >= total -> { if (reader == "A") dA += value else dB += value; note = "⚡ دوبل شلم ✓ (خوانده +${value})" }
                              taken < threshold -> { isYasa = true; val pen = -2 * announced; if (reader == "A") dA += pen else dB += pen; if (opp == "A") dA += value else dB += value; note = "⚡ دوبل شلم + یاسا (خوانده −${-pen}، حریف +${value})" }
                              else -> { if (opp == "A") dA += value else dB += value; note = "⚡ دوبل شلم ✗ (حریف +${value}، خوانده ۰)" }
                          }
                      }
                      "shalam" -> {
                          isShalam = true; val value = 2 * announced
                          when {
                              taken >= total -> { if (reader == "A") dA += value else dB += value; note = "شلم ✓ (خوانده +${value})" }
                              taken < threshold -> { isYasa = true; val pen = -2 * announced; if (reader == "A") dA += pen else dB += pen; if (opp == "A") dA += value else dB += value; note = "شلم + یاسا (خوانده −${-pen}، حریف +${value})" }
                              else -> { if (opp == "A") dA += value else dB += value; note = "شلم ✗ (حریف +${value}، خوانده ۰)" }
                          }
                      }
                      else -> {
                          when {
                              taken >= total -> { isShalam = true; val value = 2 * announced; if (reader == "A") dA += value else dB += value; note = "شلم طبیعی ✓ (۲× ${announced} = +${value})" }
                              taken >= announced -> { if (reader == "A") { dA += taken; dB += oppTaken } else { dB += taken; dA += oppTaken }; note = "عادی ✓: خوانده +${taken}، حریف +${oppTaken}" }
                              taken < threshold -> { isYasa = true; val pen = -2 * announced; if (reader == "A") dA += pen else dB += pen; if (opp == "A") dA += oppTaken else dB += oppTaken; note = "یاسا: خوانده −${2 * announced}، حریف +${oppTaken}" }
                              else -> { if (reader == "A") { dA -= announced; dB += oppTaken } else { dB -= announced; dA += oppTaken }; note = "ناموفق: خوانده −${announced}، حریف +${oppTaken}" }
                          }
                      }
                  }
                  return RoundResult(dA, dB, note, isYasa, isShalam, isDouble)
              }

              private fun computeTotals(roundsList: List<Round>, target: Int): Triple<Int, Int, String?> {
                  var totalA = 0; var totalB = 0; var runA = 0; var runB = 0; var winner: String? = null
                  for (r in roundsList) {
                      val res = computeRound(r); totalA += res.deltaA; totalB += res.deltaB; runA += res.deltaA; runB += res.deltaB
                      if (winner == null) { if (runA >= target) winner = "A" else if (runB >= target) winner = "B" }
                  }
                  if (winner == null) { if (totalA >= target) winner = "A" else if (totalB >= target) winner = "B" }
                  return Triple(totalA, totalB, winner)
              }

              private fun computePlayerStats(roundsList: List<Round>): Array<PlayerStats> {
                  val stats = Array(4) { PlayerStats() }
                  for (r in roundsList) {
                      val res = computeRound(r); stats[r.readerIndex].readCount++
                      val teamIndices = if (r.readerTeam == "A") intArrayOf(1, 3) else intArrayOf(0, 2)
                      when {
                          r.kind == "double" -> teamIndices.forEach { stats[it].doubleShalamCount++ }
                          r.kind == "shalam" -> teamIndices.forEach { stats[it].shalamCount++ }
                          r.kind == "normal" && r.taken >= (if (r.joker) 200 else 165) -> teamIndices.forEach { stats[it].shalamCount++ }
                      }
                      if (res.isYasa) teamIndices.forEach { stats[it].yasaCount++ }
                  }
                  return stats
              }

              private fun renderStats(stats: Array<PlayerStats>) {
                  llStats.removeAllViews()
                  for (i in 0..3) {
                      val s = stats[i]; val tv = TextView(this)
                      tv.text = "${displayName(i)} (تیم ${teamOfPlayer(i)}): خوانده ${s.readCount} | شلم ${s.shalamCount} | دوبل ${s.doubleShalamCount} | یاسا ${s.yasaCount}"
                      tv.setPadding(0, 6, 0, 6); tv.textSize = 12f; llStats.addView(tv)
                  }
              }

              private fun addRound() {
                  if (winnerAnnounced) { Toast.makeText(this, "بازی تمام شده! «شروع مجدد» را بزنید", Toast.LENGTH_SHORT).show(); return }
                  val readerIndex = when (rgReader.checkedRadioButtonId) { R.id.rbReader0 -> 0; R.id.rbReader1 -> 1; R.id.rbReader2 -> 2; R.id.rbReader3 -> 3; else -> { Toast.makeText(this, "خوانده را انتخاب کن", Toast.LENGTH_SHORT).show(); return } }
                  if (bidOptions.isEmpty()) return
                  val bid = bidOptions[spinnerBid.selectedItemPosition]
                  val taken = etScore.text.toString().toIntOrNull() ?: -1
                  if (taken < 0) { Toast.makeText(this, "امتیاز خوانده را وارد کن", Toast.LENGTH_SHORT).show(); return }
                  val total = if (isJokerMode) 200 else 165
                  if (taken > total) { Toast.makeText(this, "بیشتر از $total نمی‌شود", Toast.LENGTH_SHORT).show(); return }
                  rounds.add(Round(readerIndex, teamOfPlayer(readerIndex), bid.value, bid.kind, taken, isJokerMode))
                  rgReader.clearCheck(); etScore.text.clear(); spinnerBid.setSelection(0)
                  nextReaderIndex = (readerIndex + 1) % 4; syncTurnUI(); save()
                  val win = refresh(); if (win == null) playTurnSound()
              }

              private fun undo() { if (rounds.isEmpty()) return; val last = rounds.removeAt(rounds.lastIndex); nextReaderIndex = last.readerIndex; winnerAnnounced = false; syncTurnUI(); save(); refresh() }

              private fun onResetClicked() {
                  if (rounds.isEmpty()) { performReset(); return }
                  if (autoSaveBeforeReset) {
                      AlertDialog.Builder(this).setTitle("شروع مجدد").setMessage("بازی فعلی به‌صورت PDF در گالری ذخیره می‌شود و بعد بازی جدید شروع می‌شود.").setPositiveButton("ذخیره و شروع مجدد") { _, _ -> withStoragePermission { saveCurrentToGallery(false); performReset(); Toast.makeText(this, "بازی ذخیره شد و ریست شد", Toast.LENGTH_SHORT).show() } }.setNegativeButton("لغو", null).show()
                  } else {
                      AlertDialog.Builder(this).setTitle("شروع مجدد").setMessage("همه امتیازها پاک شود؟").setPositiveButton("بله، ریست کن") { _, _ -> performReset() }.setNegativeButton("لغو", null).show()
                  }
              }

              private fun performReset() { rounds.clear(); winnerAnnounced = false; stopSounds(); save(); syncTurnUI(); refresh() }

              private fun withStoragePermission(action: () -> Unit) {
                  if (Build.VERSION.SDK_INT >= 29 || Build.VERSION.SDK_INT < 23) { action(); return }
                  if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) action()
                  else { pendingStorageAction = action; requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 9001) }
              }

              override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
                  super.onRequestPermissionsResult(requestCode, permissions, grantResults)
                  if (requestCode == 9001) {
                      if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) pendingStorageAction?.invoke()
                      else Toast.makeText(this, "برای ذخیره PDF نیاز به اجازه دسترسی است", Toast.LENGTH_LONG).show()
                      pendingStorageAction = null
                  }
              }

              private fun saveCurrentToGallery(showToast: Boolean) {
                  if (rounds.isEmpty()) { if (showToast) Toast.makeText(this, "دوری برای ذخیره نیست", Toast.LENGTH_SHORT).show(); return }
                  val (totalA, totalB, winner) = computeTotals(rounds, targetScore)
                  val now = System.currentTimeMillis(); val dateText = formatShamsi(now); val fileName = "shalam_${formatShamsiForFile(now)}.pdf"
                  val game = SavedGame(now.toString(), dateText, playerNames.toList(), isJokerMode, targetScore, rounds.toList(), totalA, totalB, winner, fileName)
                  val bytes = buildPdfBytes(game); val loc = writePdfToDownloads(bytes, fileName)
                  if (loc == null) { if (showToast) Toast.makeText(this, "خطا در ذخیره PDF", Toast.LENGTH_SHORT).show(); return }
                  addGameToGallery(game)
                  if (showToast) Toast.makeText(this, "PDF ذخیره شد:\n$loc", Toast.LENGTH_LONG).show()
              }

              @Suppress("DEPRECATION")
              private fun buildPdfBytes(game: SavedGame): ByteArray {
                  val document = PdfDocument(); val pageWidth = 595; val pageHeight = 842; val margin = 40f; val contentWidth = (pageWidth - 2 * margin).toInt()
                  val textPaint = Paint().apply { isAntiAlias = true; color = Color.BLACK; textSize = 10f }
                  val smallPaint = Paint().apply { isAntiAlias = true; color = 0xFF444444.toInt(); textSize = 9f }
                  val titlePaint = Paint().apply { isAntiAlias = true; color = Color.BLACK; textSize = 18f; isFakeBoldText = true }
                  val boldPaint = Paint().apply { isAntiAlias = true; color = Color.BLACK; textSize = 12f; isFakeBoldText = true }
                  var pageNumber = 1
                  var currentPage = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                  var canvas = currentPage.canvas; canvas.drawColor(Color.WHITE); var y = margin + 20f
                  fun buildLayout(text: String, paint: Paint): StaticLayout = if (Build.VERSION.SDK_INT >= 23) StaticLayout.Builder.obtain(text, 0, text.length, paint, contentWidth).setAlignment(Layout.Alignment.ALIGN_NORMAL).setTextDirection(TextDirectionHeuristics.RTL).setIncludePad(false).build() else StaticLayout(text, paint, contentWidth, Layout.Alignment.ALIGN_NORMAL, 1f, 0f, false)
                  fun drawLine(text: String, paint: Paint) {
                      val layout = buildLayout(text, paint)
                      if (y + layout.height > pageHeight - margin) { document.finishPage(currentPage); pageNumber++; currentPage = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()); canvas = currentPage.canvas; canvas.drawColor(Color.WHITE); y = margin }
                      canvas.save(); canvas.translate(margin, y); layout.draw(canvas); canvas.restore(); y += layout.height + 3f
                  }
                  drawLine("صورت‌جلسه بازی شلم", titlePaint)
                  drawLine("تاریخ: ${game.dateText}", smallPaint)
                  drawLine("نوع: ${if (game.isJokerMode) "۲۰۰ تایی (با جوکر)" else "۱۶۵ تایی (بدون جوکر)"}", smallPaint)
                  drawLine("سقف: ${game.targetScore}", smallPaint)
                  drawLine("", smallPaint)
                  drawLine("تیم A: ${displayNameOr(game.playerNames, 1)} و ${displayNameOr(game.playerNames, 3)}", textPaint)
                  drawLine("تیم B: ${displayNameOr(game.playerNames, 0)} و ${displayNameOr(game.playerNames, 2)}", textPaint)
                  drawLine("", smallPaint); drawLine("شرح کامل دورها:", boldPaint); drawLine("────────────────────", smallPaint)
                  val results = game.rounds.map { computeRound(it) }; var cumA = 0; var cumB = 0
                  game.rounds.forEachIndexed { i, r ->
                      val res = results[i]; cumA += res.deltaA; cumB += res.deltaB
                      val readerName = displayNameOr(game.playerNames, r.readerIndex)
                      val flags = buildString { if (r.joker) append(" [جوکر]"); if (r.kind == "double") append(" [دوبل شلم]") else if (r.kind == "shalam" || res.isShalam) append(" [شلم]"); if (res.isYasa) append(" [یاسا]") }
                      drawLine("دور ${i + 1}: خوانده $readerName (تیم ${r.readerTeam}) — اعلام ${r.announced} — گرفت ${r.taken}$flags", textPaint)
                      drawLine("  A: ${signed(res.deltaA)} → $cumA   |   B: ${signed(res.deltaB)} → $cumB", smallPaint)
                      drawLine("  ${res.note}", smallPaint)
                  }
                  drawLine("", smallPaint); drawLine("────────────────────", smallPaint)
                  drawLine("امتیاز نهایی:   A = ${game.finalA}   |   B = ${game.finalB}", boldPaint)
                  game.winner?.let {
                      val w = if (it == "A") "تیم A" else "تیم B"
                      val wNames = if (it == "A") "${displayNameOr(game.playerNames, 1)} و ${displayNameOr(game.playerNames, 3)}" else "${displayNameOr(game.playerNames, 0)} و ${displayNameOr(game.playerNames, 2)}"
                      drawLine("برنده: $w ($wNames)", boldPaint)
                  }
                  drawLine("", smallPaint); drawLine("آمار خواندن و یاسا:", boldPaint)
                  val stats = computePlayerStats(game.rounds)
                  for (i in 0..3) { val s = stats[i]; drawLine("${displayNameOr(game.playerNames, i)}: خوانده ${s.readCount} | شلم ${s.shalamCount} | دوبل ${s.doubleShalamCount} | یاسا ${s.yasaCount}", smallPaint) }
                  document.finishPage(currentPage); val baos = ByteArrayOutputStream(); document.writeTo(baos); document.close(); return baos.toByteArray()
              }

              @Suppress("NewApi")
              private fun writePdfToDownloads(bytes: ByteArray, fileName: String): String? {
                  return try {
                      if (Build.VERSION.SDK_INT >= 29) {
                          val values = ContentValues().apply { put(MediaStore.Downloads.DISPLAY_NAME, fileName); put(MediaStore.Downloads.MIME_TYPE, "application/pdf"); put(MediaStore.Downloads.IS_PENDING, 1) }
                          val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
                          contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                          values.clear(); values.put(MediaStore.Downloads.IS_PENDING, 0); contentResolver.update(uri, values, null, null)
                          "Downloads/$fileName"
                      } else {
                          val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                          if (!dir.exists()) dir.mkdirs()
                          val file = File(dir, fileName); file.outputStream().use { it.write(bytes) }; "Downloads/$fileName"
                      }
                  } catch (e: Exception) { e.printStackTrace(); null }
              }

              private fun showGalleryDialog() {
                  val games = loadGallery()
                  if (games.isEmpty()) { AlertDialog.Builder(this).setTitle("🗂 گالری بازی‌ها").setMessage("هنوز بازی‌ای ذخیره نشده.").setPositiveButton("باشه", null).show(); return }
                  val items = games.map { g -> val wName = when (g.winner) { "A" -> "تیم A"; "B" -> "تیم B"; else -> "بدون برنده" }; "${g.dateText}\nA=${g.finalA} | B=${g.finalB} | برنده: $wName" }.toTypedArray()
                  AlertDialog.Builder(this).setTitle("🗂 گالری (${games.size})").setItems(items) { _, which -> showSavedGameDialog(games[which]) }.setNegativeButton("بستن", null).show()
              }

              private fun showSavedGameDialog(game: SavedGame) {
                  val stats = computePlayerStats(game.rounds)
                  val details = buildString {
                      append("تاریخ: ${game.dateText}\n"); append("نوع: ${if (game.isJokerMode) "۲۰۰ تایی" else "۱۶۵ تایی"}\n"); append("سقف: ${game.targetScore}\n")
                      append("تیم A: ${displayNameOr(game.playerNames, 1)} و ${displayNameOr(game.playerNames, 3)}\n"); append("تیم B: ${displayNameOr(game.playerNames, 0)} و ${displayNameOr(game.playerNames, 2)}\n")
                      append("دورها: ${game.rounds.size}\n"); append("نهایی: A=${game.finalA} | B=${game.finalB}\n")
                      game.winner?.let { append("برنده: ${if (it == "A") "تیم A" else "تیم B"}\n") }
                      append("\nآمار:\n")
                      for (i in 0..3) { val s = stats[i]; append("${displayNameOr(game.playerNames, i)}: خوانده ${s.readCount} | شلم ${s.shalamCount} | دوبل ${s.doubleShalamCount} | یاسا ${s.yasaCount}\n") }
                      append("\nفایل: Downloads/${game.pdfFileName}")
                  }
                  AlertDialog.Builder(this).setTitle("جزئیات بازی").setMessage(details).setPositiveButton("تولید مجدد PDF") { _, _ -> withStoragePermission { val bytes = buildPdfBytes(game); val loc = writePdfToDownloads(bytes, game.pdfFileName); if (loc != null) Toast.makeText(this, "ذخیره شد:\n$loc", Toast.LENGTH_LONG).show() } }.setNegativeButton("بستن", null).show()
              }

              private fun loadGallery(): List<SavedGame> {
                  val json = prefs.getString("gallery", null) ?: return emptyList()
                  val result = mutableListOf<SavedGame>()
                  try {
                      val arr = JSONArray(json)
                      for (i in 0 until arr.length()) {
                          val o = arr.getJSONObject(i); val namesArr = o.getJSONArray("playerNames"); val names = List(namesArr.length()) { namesArr.getString(it) }
                          val roundsArr = o.getJSONArray("rounds"); val roundsList = mutableListOf<Round>()
                          for (j in 0 until roundsArr.length()) { val ro = roundsArr.getJSONObject(j); roundsList.add(Round(ro.getInt("readerIndex"), ro.getString("readerTeam"), ro.getInt("announced"), ro.getString("kind"), ro.getInt("taken"), ro.getBoolean("joker"))) }
                          result.add(SavedGame(o.getString("id"), o.getString("dateText"), names, o.getBoolean("isJokerMode"), o.getInt("targetScore"), roundsList, o.getInt("finalA"), o.getInt("finalB"), if (o.isNull("winner")) null else o.optString("winner"), o.getString("pdfFileName")))
                      }
                  } catch (_: Exception) {}
                  return result
              }

              private fun saveGallery(games: List<SavedGame>) {
                  val arr = JSONArray()
                  for (g in games) {
                      val o = JSONObject(); o.put("id", g.id); o.put("dateText", g.dateText); o.put("playerNames", JSONArray(g.playerNames)); o.put("isJokerMode", g.isJokerMode); o.put("targetScore", g.targetScore)
                      val roundsArr = JSONArray()
                      for (r in g.rounds) { val ro = JSONObject(); ro.put("readerIndex", r.readerIndex); ro.put("readerTeam", r.readerTeam); ro.put("announced", r.announced); ro.put("kind", r.kind); ro.put("taken", r.taken); ro.put("joker", r.joker); roundsArr.put(ro) }
                      o.put("rounds", roundsArr); o.put("finalA", g.finalA); o.put("finalB", g.finalB)
                      if (g.winner == null) o.put("winner", JSONObject.NULL) else o.put("winner", g.winner)
                      o.put("pdfFileName", g.pdfFileName); arr.put(o)
                  }
                  prefs.edit().putString("gallery", arr.toString()).apply()
              }

              private fun addGameToGallery(game: SavedGame) { val games = loadGallery().toMutableList(); games.add(0, game); while (games.size > 50) games.removeAt(games.lastIndex); saveGallery(games) }

              private fun formatShamsi(ts: Long): String {
                  val cal = Calendar.getInstance().apply { timeInMillis = ts }; val (jy, jm, jd) = gregorianToJalali(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
                  val h = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0'); val m = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
                  return "$jy/${jm.toString().padStart(2, '0')}/${jd.toString().padStart(2, '0')} $h:$m"
              }

              private fun formatShamsiForFile(ts: Long): String {
                  val cal = Calendar.getInstance().apply { timeInMillis = ts }; val (jy, jm, jd) = gregorianToJalali(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
                  val h = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0'); val m = cal.get(Calendar.MINUTE).toString().padStart(2, '0'); val s = cal.get(Calendar.SECOND).toString().padStart(2, '0')
                  return "${jy}-${jm.toString().padStart(2, '0')}-${jd.toString().padStart(2, '0')}_${h}-${m}-${s}"
              }

              private fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
                  val gDaysInMonth = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
                  val gy2 = if (gm > 2) gy + 1 else gy
                  var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gDaysInMonth.take(gm - 1).sum()
                  var jy = -1595 + (33 * (days / 12053)); days %= 12053; jy += 4 * (days / 1461); days %= 1461
                  if (days > 365) { jy += (days - 1) / 365; days = (days - 1) % 365 }
                  val jm: Int; val jd: Int
                  if (days < 186) { jm = 1 + days / 31; jd = 1 + days % 31 } else { jm = 7 + (days - 186) / 30; jd = 1 + (days - 186) % 30 }
                  return Triple(jy, jm, jd)
              }

              private fun refresh(): String? {
                  val results = mutableListOf<RoundResult>(); var totalA = 0; var totalB = 0
                  for (r in rounds) { val res = computeRound(r); totalA += res.deltaA; totalB += res.deltaB; results.add(res) }
                  tvScoreA.text = totalA.toString(); tvScoreB.text = totalB.toString()
                  tvTarget.text = if (isJokerMode) "سقف: $targetScore (شلم ۲۰۰ تایی با جوکر)" else "سقف: $targetScore (شلم معمولی ۱۶۵ تایی)"
                  tvTeamALabel.text = "تیم A: ${displayName(1)} و ${displayName(3)}"; tvTeamBLabel.text = "تیم B: ${displayName(0)} و ${displayName(2)}"
                  var winner: String? = null; var runA = 0; var runB = 0
                  for (res in results) { runA += res.deltaA; runB += res.deltaB; if (winner == null) { if (runA >= targetScore) winner = "A" else if (runB >= targetScore) winner = "B" } }
                  if (winner == null) { if (totalA >= targetScore) winner = "A" else if (totalB >= targetScore) winner = "B" }
                  tvDiff.text = when (winner) { "A" -> "🏆 برنده: تیم A — ${displayName(1)} و ${displayName(3)}"; "B" -> "🏆 برنده: تیم B — ${displayName(0)} و ${displayName(2)}"; else -> "اختلاف: ${abs(totalA - totalB)} | سقف: $targetScore" }
                  tvDiff.setTextColor(if (winner != null) 0xFF2E7D32.toInt() else 0xFF000000.toInt()); tvDiff.textSize = if (winner != null) 17f else 15f
                  tvScoreA.setTextColor(ColorStateList.valueOf(if (totalA >= targetScore) 0xFF2E7D32.toInt() else 0xFF000000.toInt()))
                  tvScoreB.setTextColor(ColorStateList.valueOf(if (totalB >= targetScore) 0xFF2E7D32.toInt() else 0xFF000000.toInt()))
                  if (winner != null && !winnerAnnounced) { winnerAnnounced = true; playWinAlarm(); save() }
                  renderHistory(results); renderStats(computePlayerStats(rounds)); return winner
              }

              private fun renderHistory(results: List<RoundResult>) {
                  llHistory.removeAllViews()
                  if (rounds.isEmpty()) { val tv = TextView(this); tv.text = "هنوز دوری ثبت نشده"; tv.setPadding(0, 16, 0, 16); llHistory.addView(tv); return }
                  var cumA = 0; var cumB = 0; val cumList = mutableListOf<Pair<Int, Int>>()
                  for (res in results) { cumA += res.deltaA; cumB += res.deltaB; cumList.add(cumA to cumB) }
                  for (i in rounds.indices.reversed()) {
                      val r = rounds[i]; val res = results[i]; val (cA, cB) = cumList[i]; val readerName = displayName(r.readerIndex)
                      val tv = TextView(this)
                      tv.text = buildString {
                          append("دور ${i + 1}: خوانده $readerName (تیم ${r.readerTeam})")
                          if (r.joker) append(" 🃏")
                          if (r.kind == "double") append(" ⚡[دوبل شلم]") else if (r.kind == "shalam" || res.isShalam) append(" [شلم]")
                          if (res.isYasa) append(" [یاسا]")
                          append("\n  اعلام: ${r.announced} | گرفت: ${r.taken}")
                          append("\n  A: ${signed(res.deltaA)} → $cA   |   B: ${signed(res.deltaB)} → $cB")
                          if (res.note.isNotEmpty()) { append("\n  "); append(res.note) }
                      }
                      tv.setPadding(0, 10, 0, 10); tv.textSize = 12f
                      when { res.isDouble -> tv.setBackgroundColor(0x20FFC107); res.isShalam -> tv.setBackgroundColor(0x152E7D32); res.isYasa -> tv.setBackgroundColor(0x15C62828) }
                      llHistory.addView(tv)
                  }
              }

              private fun signed(n: Int) = if (n >= 0) "+$n" else n.toString()

              private fun save() {
                  val arr = JSONArray()
                  for (r in rounds) { val obj = JSONObject(); obj.put("readerIndex", r.readerIndex); obj.put("readerTeam", r.readerTeam); obj.put("announced", r.announced); obj.put("kind", r.kind); obj.put("taken", r.taken); obj.put("joker", r.joker); arr.put(obj) }
                  val playersArr = JSONArray(); for (n in playerNames) playersArr.put(n)
                  prefs.edit().putString("rounds", arr.toString()).putString("players", playersArr.toString()).putInt("target", targetScore).putBoolean("jokerMode", isJokerMode).putInt("nextReader", nextReaderIndex).putBoolean("initialized", initialized).putBoolean("winnerAnnounced", winnerAnnounced).putBoolean("autoSaveBeforeReset", autoSaveBeforeReset).apply()
              }

              private fun load() {
                  targetScore = prefs.getInt("target", 1600); isJokerMode = prefs.getBoolean("jokerMode", true); nextReaderIndex = prefs.getInt("nextReader", 0); initialized = prefs.getBoolean("initialized", false); winnerAnnounced = prefs.getBoolean("winnerAnnounced", false); autoSaveBeforeReset = prefs.getBoolean("autoSaveBeforeReset", true)
                  val pJson = prefs.getString("players", null)
                  if (pJson != null) { try { val arr = JSONArray(pJson); for (i in 0 until minOf(arr.length(), 4)) playerNames[i] = arr.optString(i, "") } catch (_: Exception) {} }
                  rounds.clear(); val json = prefs.getString("rounds", null) ?: return
                  try { val arr = JSONArray(json); for (i in 0 until arr.length()) { val o = arr.getJSONObject(i); rounds.add(Round(o.getInt("readerIndex"), o.getString("readerTeam"), o.getInt("announced"), o.getString("kind"), o.getInt("taken"), o.getBoolean("joker"))) } } catch (_: Exception) {}
              }
          }

          class TurnCircleView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
              private val names = arrayOf("نفر ۱", "نفر ۲", "نفر ۳", "نفر ۴"); private var activeIndex = 0
              private val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG); private val activePaint = Paint(Paint.ANTI_ALIAS_FLAG)
              private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textAlign = Paint.Align.CENTER }
              private val activeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textAlign = Paint.Align.CENTER; isFakeBoldText = true }
              private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF546E7A.toInt(); strokeWidth = 4f; style = Paint.Style.STROKE }
              private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE3F2FD.toInt() }
              fun updateState(playerNames: Array<String>, current: Int) { for (i in 0..3) names[i] = playerNames[i]; activeIndex = current; invalidate() }
              override fun onDraw(canvas: Canvas) {
                  super.onDraw(canvas); val w = width.toFloat(); val h = height.toFloat(); val cx = w / 2f; val cy = h / 2f; val radius = minOf(w, h) * 0.36f
                  canvas.drawCircle(cx, cy, radius * 0.42f, centerPaint)
                  val centerText = "نوبت بعدی:\n${names[activeIndex]}\n(تیم ${if (activeIndex % 2 == 0) "B" else "A"})"
                  textPaint.textSize = radius * 0.14f; val lines = centerText.split("\n"); val lineH = radius * 0.18f
                  lines.forEachIndexed { idx, line -> canvas.drawText(line, cx, cy + (idx - (lines.size - 1) / 2f) * lineH, textPaint) }
                  val positions = arrayOf(floatArrayOf(cx, cy - radius), floatArrayOf(cx - radius, cy), floatArrayOf(cx, cy + radius), floatArrayOf(cx + radius, cy))
                  val boxW = radius * 0.72f; val boxH = radius * 0.42f
                  for (i in 0..3) {
                      val start = positions[i]; val end = positions[(i + 1) % 4]; val dx = end[0] - start[0]; val dy = end[1] - start[1]
                      val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
                      val sx = start[0] + dx / len * (boxW * 0.55f); val sy = start[1] + dy / len * (boxH * 0.85f)
                      val ex = end[0] - dx / len * (boxW * 0.55f); val ey = end[1] - dy / len * (boxH * 0.85f)
                      canvas.drawLine(sx, sy, ex, ey, arrowPaint)
                      val angle = kotlin.math.atan2((ey - sy).toDouble(), (ex - sx).toDouble()); val headLen = radius * 0.12f
                      val a1 = angle + Math.PI * 0.80; val a2 = angle - Math.PI * 0.80
                      canvas.drawLine(ex, ey, ex + (headLen * kotlin.math.cos(a1)).toFloat(), ey + (headLen * kotlin.math.sin(a1)).toFloat(), arrowPaint)
                      canvas.drawLine(ex, ey, ex + (headLen * kotlin.math.cos(a2)).toFloat(), ey + (headLen * kotlin.math.sin(a2)).toFloat(), arrowPaint)
                  }
                  for (i in 0..3) {
                      val px = positions[i][0]; val py = positions[i][1]; val rect = RectF(px - boxW / 2, py - boxH / 2, px + boxW / 2, py + boxH / 2)
                      if (i == activeIndex) { activePaint.color = 0xFFFFB300.toInt(); canvas.drawRoundRect(rect, 14f, 14f, activePaint) }
                      else { boxPaint.color = 0xFFF5F5F5.toInt(); boxPaint.style = Paint.Style.FILL; canvas.drawRoundRect(rect, 14f, 14f, boxPaint); boxPaint.style = Paint.Style.STROKE; boxPaint.color = 0xFF9E9E9E.toInt(); boxPaint.strokeWidth = 2f; canvas.drawRoundRect(rect, 14f, 14f, boxPaint) }
                      val tp = if (i == activeIndex) activeTextPaint else textPaint; val team = if (i % 2 == 0) "B" else "A"
                      tp.textSize = boxW * 0.17f; canvas.drawText(names[i], px, py - boxH * 0.05f, tp); tp.textSize = boxW * 0.14f; canvas.drawText("تیم $team", px, py + boxH * 0.30f, tp)
                  }
              }
          }
          EOF

      - name: Build debug APK
        run: gradle assembleDebug --no-daemon --stacktrace

      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: shalam-apk
          path: app/build/outputs/apk/debug/*.apk
