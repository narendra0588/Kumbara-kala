package com.mindmatrix.kumbarakala

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

class MainActivity : Activity() {
    private val clayDeep = Color.rgb(92, 43, 31)
    private val clay = Color.rgb(168, 93, 63)
    private val turmeric = Color.rgb(215, 154, 43)
    private val leaf = Color.rgb(63, 107, 75)
    private val indigo = Color.rgb(49, 68, 104)
    private val paper = Color.rgb(255, 247, 234)
    private val ink = Color.rgb(54, 42, 34)

    private lateinit var rootHost: FrameLayout
    private lateinit var artisanName: EditText
    private lateinit var artisanVillage: EditText
    private lateinit var artisanPhone: EditText

    private var currentScreen: Screen = Screen.Home
    private var selectedProduct = products.first()
    private var selectedTemplate = CardTemplate.Museum
    private var selectedLanguage = SaleLanguage.English
    private var generationIndex = 0
    private var currentStory = StoryGenerator.generate(selectedProduct, selectedTemplate, selectedLanguage, generationIndex)
    private var latestCard: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = paper
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        rootHost = FrameLayout(this).apply { setBackgroundColor(paper) }
        setContentView(rootHost)
        showSplash()
    }

    @Deprecated("Simple single-activity back navigation for the internship demo.")
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (currentScreen is Screen.ProductDetail) showHome(false) else super.onBackPressed()
    }

    private fun showSplash() {
        val splash = texturedRoot().apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(28), dp(28), dp(28))
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.ic_launcher)
            alpha = 0f
            scaleX = 0.7f
            scaleY = 0.7f
        }
        val title = TextView(this).apply {
            text = "Kumbara-Kala"
            textSize = 36f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(clayDeep)
            gravity = Gravity.CENTER
            alpha = 0f
            setPadding(0, dp(16), 0, 0)
        }
        val subtitle = TextView(this).apply {
            text = "Legacy Branding Studio"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(leaf)
            gravity = Gravity.CENTER
            alpha = 0f
            setPadding(0, dp(4), 0, 0)
        }
        splash.addView(logo, LinearLayout.LayoutParams(dp(116), dp(116)))
        splash.addView(title)
        splash.addView(subtitle)
        rootHost.removeAllViews()
        rootHost.addView(splash)
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(520).setInterpolator(DecelerateInterpolator()).start()
        title.animate().alpha(1f).translationY(-dp(4).toFloat()).setStartDelay(160).setDuration(420).start()
        subtitle.animate().alpha(1f).translationY(-dp(4).toFloat()).setStartDelay(260).setDuration(420).start()
        splash.postDelayed({ showHome(true) }, 1150)
    }

    private fun showHome(firstLaunch: Boolean) {
        currentScreen = Screen.Home
        val screen = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(paper)
        }
        val root = texturedRoot().apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(34), dp(16), dp(28))
        }
        root.addView(hero())
        root.addView(ornamentStrip())
        root.addView(sectionHeader("Artisan Studio", "Maker details appear on every generated card"))
        root.addView(profilePanel())
        root.addView(sectionHeader("Clay Gallery", "Open a product and design its benefit card"))
        root.addView(productGrid())
        root.addView(sectionHeader("Impact Goals", "Revival, eco-living, and visual marketing"))
        root.addView(impactPanel())
        screen.addView(root)
        swapScreen(screen, firstLaunch)
    }

    private fun showProduct(product: ClayProduct) {
        currentScreen = Screen.ProductDetail(product.id)
        selectedProduct = product
        selectedTemplate = CardTemplate.Museum
        generationIndex = 0

        val previewImage = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.WHITE)
            elevation = dp(5).toFloat()
        }
        val storyPreview = TextView(this).bodyText().apply {
            setPadding(0, dp(8), 0, dp(10))
        }
        val templateRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val languageRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        fun renderCard() {
            generationIndex += 1
            currentStory = StoryGenerator.generate(selectedProduct, selectedTemplate, selectedLanguage, generationIndex)
            storyPreview.text = "${currentStory.badge} | ${currentStory.heading}\n${currentStory.highlight}\n${currentStory.body}"
            latestCard = createBenefitCard(selectedProduct, currentStory, selectedTemplate)
            previewImage.setImageBitmap(latestCard)
            previewImage.alpha = 0f
            previewImage.scaleX = 0.96f
            previewImage.scaleY = 0.96f
            previewImage.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(260).start()
        }

        fun refreshTemplates() {
            templateRow.removeAllViews()
            CardTemplate.values().forEach { template ->
                templateRow.addView(pillButton(template.label, template == selectedTemplate) {
                    selectedTemplate = template
                    generationIndex = 0
                    refreshTemplates()
                    renderCard()
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)).apply { marginEnd = dp(8) })
            }
        }

        fun refreshLanguages() {
            languageRow.removeAllViews()
            SaleLanguage.values().forEach { language ->
                languageRow.addView(pillButton(language.label, language == selectedLanguage) {
                    selectedLanguage = language
                    generationIndex = 0
                    refreshLanguages()
                    renderCard()
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42)).apply { marginEnd = dp(8) })
            }
        }

        val screen = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(paper)
        }
        val root = texturedRoot().apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(30))
        }
        root.addView(topBar(product.name))
        root.addView(productHero(product))
        root.addView(sectionHeader("Card Looks", "Swipe like photo filters and pick a premium design"))
        root.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(templateRow)
        })
        root.addView(sectionHeader("Sales Language", "Create buyer-friendly copy for different customers"))
        root.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(languageRow)
        })
        root.addView(sectionHeader("Benefit Card", "High-quality image card with highlighted benefit and maker details"))
        root.addView(storyPreview)
        root.addView(previewImage, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(actionPanel(product, ::renderCard))
        screen.addView(root)
        swapScreen(screen, false)
        refreshTemplates()
        refreshLanguages()
        renderCard()
    }

    private fun hero(): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(18))
            background = roundedGradient(clayDeep, clay, 26)
            elevation = dp(6).toFloat()
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(TextView(context).apply {
                    text = "STATE PRIDE | CLAY CRAFT GALLERY"
                    textSize = 11.5f
                    letterSpacing = 0.05f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(Color.rgb(255, 230, 181))
                }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                addView(ImageView(context).apply {
                    setImageResource(R.drawable.ic_launcher)
                    alpha = 0.92f
                }, LinearLayout.LayoutParams(dp(42), dp(42)))
            })
            addView(TextView(context).apply {
                text = "Kumbara-Kala"
                textSize = 34f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setPadding(0, dp(4), 0, 0)
            })
            addView(TextView(context).apply {
                text = "Legacy branding for clay artisans"
                textSize = 15.5f
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(255, 237, 205))
                setPadding(0, dp(2), 0, dp(10))
            })
            addView(TextView(context).apply {
                text = "Create beautiful benefit cards and share them instantly."
                textSize = 14.5f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setLineSpacing(3f, 1.06f)
            })
            addView(TextView(context).apply {
                text = "Gallery -> Card Look -> Language -> Share"
                textSize = 13f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.rgb(255, 244, 219))
                setPadding(0, dp(14), 0, 0)
            })
        }
    }

    private fun statsStrip(): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(14), 0, 0)
        }
        listOf("4 Products" to "Gallery", "7 Looks" to "Cards", "9 Languages" to "Sales").forEachIndexed { index, item ->
            row.addView(miniStat(item.first, item.second), LinearLayout.LayoutParams(0, dp(86), 1f).apply {
                if (index < 2) marginEnd = dp(8)
            })
        }
        return row
    }

    private fun miniStat(value: String, label: String): View {
        return LinearLayout(this).cardStyle(18, Color.WHITE).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            addView(TextView(context).apply {
                text = value
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(clayDeep)
                gravity = Gravity.CENTER
            })
            addView(TextView(context).apply {
                text = label
                textSize = 12f
                setTextColor(Color.rgb(105, 88, 74))
            })
        }
    }

    private fun ornamentStrip(): View {
        return object : View(this) {
            private val line = paint(Color.argb(115, 168, 93, 63), Paint.Style.STROKE, dp(1).toFloat())
            private val dot = paint(turmeric)

            override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
                setMeasuredDimension(View.MeasureSpec.getSize(widthMeasureSpec), dp(34))
            }

            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val cy = height / 2f
                canvas.drawLine(dp(24).toFloat(), cy, width / 2f - dp(38), cy, line)
                canvas.drawLine(width / 2f + dp(38), cy, width - dp(24).toFloat(), cy, line)
                canvas.drawCircle(width / 2f, cy, dp(5).toFloat(), dot)
                canvas.drawCircle(width / 2f - dp(18), cy, dp(3).toFloat(), dot)
                canvas.drawCircle(width / 2f + dp(18), cy, dp(3).toFloat(), dot)
            }
        }
    }

    private fun profilePanel(): View {
        val panel = LinearLayout(this).cardStyle().apply { orientation = LinearLayout.VERTICAL }
        artisanName = input("Potter name", currentTextOrDefault(::artisanName, "Smt. Lakshmi Kumbara"))
        artisanVillage = input("Village / heritage", currentTextOrDefault(::artisanVillage, "Mysuru clay craft, Karnataka"))
        artisanPhone = input("Phone number", currentTextOrDefault(::artisanPhone, "+91 98765 43210")).apply {
            inputType = InputType.TYPE_CLASS_PHONE
        }
        panel.addView(label("Maker name"))
        panel.addView(artisanName)
        panel.addView(label("Village / craft heritage"))
        panel.addView(artisanVillage)
        panel.addView(label("Customer contact"))
        panel.addView(artisanPhone)
        return panel
    }

    private fun productGrid(): View {
        val grid = GridLayout(this).apply {
            columnCount = 2
            useDefaultMargins = true
        }
        products.forEachIndexed { index, product ->
            val tile = productTile(product).apply {
                alpha = 0f
                scaleX = 0.94f
                scaleY = 0.94f
                postDelayed({
                    animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(DecelerateInterpolator()).start()
                }, (index * 80L) + 120L)
            }
            grid.addView(tile, GridLayout.LayoutParams().apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(0, 0, 0, dp(12))
            })
        }
        return grid
    }

    private fun productTile(product: ClayProduct): View {
        return LinearLayout(this).cardStyle(22, Color.rgb(255, 252, 244)).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(12), dp(12), dp(12), dp(14))
            isClickable = true
            foreground = selectableBorderless()
            setOnClickListener { showProduct(product) }
            addView(ImageView(context).apply {
                setImageResource(product.imageRes)
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(124))
            })
            addView(TextView(context).apply {
                text = product.name
                textSize = 16.5f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(clayDeep)
            })
            addView(TextView(context).apply {
                text = product.shortBenefit
                textSize = 12.5f
                gravity = Gravity.CENTER
                setTextColor(Color.rgb(91, 82, 72))
                setPadding(0, dp(3), 0, dp(8))
            })
            addView(TextView(context).apply {
                text = "Open studio"
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(leaf)
            })
        }
    }

    private fun topBar(title: String): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(12))
            addView(Button(context).apply {
                text = "<"
                textSize = 20f
                setTextColor(clayDeep)
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener { showHome(false) }
            }, LinearLayout.LayoutParams(dp(50), dp(46)))
            addView(TextView(context).apply {
                text = title
                textSize = 21f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(clayDeep)
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        }
    }

    private fun productHero(product: ClayProduct): View {
        return LinearLayout(this).cardStyle(26, Color.rgb(255, 251, 241)).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(18))
            addView(ImageView(context).apply {
                setImageResource(product.imageRes)
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(224))
            })
            addView(TextView(context).apply {
                text = product.name
                textSize = 28f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(clayDeep)
            })
            addView(TextView(context).apply {
                text = product.detail
                textSize = 15f
                setTextColor(Color.rgb(79, 66, 55))
                setLineSpacing(3f, 1.08f)
                setPadding(0, dp(6), 0, 0)
            })
        }
    }

    private fun actionPanel(product: ClayProduct, regenerate: () -> Unit): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(14), 0, 0)
            addView(actionButton("Generate Fresh Card", turmeric, regenerate), LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)))
            val shareRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(8), 0, 0)
            }
            shareRow.addView(actionButton("WhatsApp Status", leaf) {
                shareLatestCard(product, true)
            }, LinearLayout.LayoutParams(0, dp(56), 1f).apply { marginEnd = dp(8) })
            shareRow.addView(actionButton("Other Apps", indigo) {
                shareLatestCard(product, false)
            }, LinearLayout.LayoutParams(0, dp(56), 1f))
            addView(shareRow)
        }
    }

    private fun productScience(product: ClayProduct): View {
        return LinearLayout(this).cardStyle().apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            addView(TextView(context).apply {
                text = "Highlighted Buyer Benefits"
                textSize = 19f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(clayDeep)
            })
            product.benefits.forEach { benefit ->
                addView(TextView(context).apply {
                    text = "- $benefit"
                    textSize = 14.5f
                    setTextColor(ink)
                    setLineSpacing(3f, 1.08f)
                    setPadding(0, dp(9), 0, 0)
                })
            }
        }
    }

    private fun impactPanel(): View {
        val panel = LinearLayout(this).cardStyle().apply { orientation = LinearLayout.VERTICAL }
        listOf(
            "Handicraft Revival" to "Rebrands traditional pottery for modern health-conscious customers.",
            "Eco-Friendly Living" to "Promotes clay as a practical alternative to plastic and coated cookware.",
            "Digital Branding" to "Teaches artisans how visual storytelling improves customer trust."
        ).forEach { item ->
            panel.addView(TextView(this).apply {
                text = item.first
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(clayDeep)
                setPadding(0, dp(4), 0, 0)
            })
            panel.addView(TextView(this).apply {
                text = item.second
                textSize = 14f
                setTextColor(Color.rgb(84, 70, 59))
                setPadding(0, dp(3), 0, dp(9))
            })
        }
        return panel
    }

    private fun createBenefitCard(product: ClayProduct, story: Story, template: CardTemplate): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        when (template) {
            CardTemplate.Museum -> drawMuseumCard(canvas, width, height, product, story)
            CardTemplate.Wellness -> drawWellnessCard(canvas, width, height, product, story)
            CardTemplate.Eco -> drawEcoCard(canvas, width, height, product, story)
            CardTemplate.Heritage -> drawHeritageCard(canvas, width, height, product, story)
            CardTemplate.Premium -> drawPremiumCard(canvas, width, height, product, story)
            CardTemplate.Festival -> drawFestivalCard(canvas, width, height, product, story)
            CardTemplate.Minimal -> drawMinimalCard(canvas, width, height, product, story)
        }
        return bitmap
    }

    private fun drawMuseumCard(canvas: Canvas, width: Int, height: Int, product: ClayProduct, story: Story) {
        drawBase(canvas, width, height, Color.rgb(250, 238, 213), Color.rgb(227, 196, 151))
        canvas.drawRoundRect(RectF(86f, 86f, 994f, 500f), 42f, 42f, paint(Color.argb(80, 255, 255, 255)))
        drawMandala(canvas, 190f, 145f, 120f)
        drawMandala(canvas, 900f, 410f, 130f)
        drawProductMedallion(canvas, product, 540f, 306f, 360f, Color.rgb(255, 246, 225), turmeric)
        drawInfoCard(canvas, product, story, RectF(70f, 530f, 1010f, 1248f), clayDeep, turmeric)
    }

    private fun drawWellnessCard(canvas: Canvas, width: Int, height: Int, product: ClayProduct, story: Story) {
        drawBase(canvas, width, height, Color.rgb(255, 248, 235), Color.rgb(239, 224, 193))
        canvas.drawCircle(540f, 300f, 285f, paint(Color.argb(58, 215, 154, 43)))
        drawProductMedallion(canvas, product, 540f, 302f, 350f, Color.rgb(255, 250, 236), leaf)
        drawInfoCard(canvas, product, story, RectF(72f, 520f, 1008f, 1235f), clayDeep, leaf)
    }

    private fun drawEcoCard(canvas: Canvas, width: Int, height: Int, product: ClayProduct, story: Story) {
        drawBase(canvas, width, height, Color.rgb(236, 246, 229), Color.rgb(255, 248, 220))
        canvas.drawCircle(900f, 145f, 210f, paint(Color.argb(58, 63, 107, 75)))
        drawProductMedallion(canvas, product, 540f, 316f, 350f, Color.rgb(248, 255, 239), leaf)
        drawInfoCard(canvas, product, story, RectF(78f, 540f, 1002f, 1248f), leaf, clayDeep)
    }

    private fun drawHeritageCard(canvas: Canvas, width: Int, height: Int, product: ClayProduct, story: Story) {
        drawBase(canvas, width, height, Color.rgb(255, 241, 216), Color.rgb(236, 204, 158))
        drawMandala(canvas, 540f, 272f, 230f)
        drawProductMedallion(canvas, product, 540f, 314f, 365f, Color.rgb(255, 244, 222), turmeric)
        drawInfoCard(canvas, product, story, RectF(64f, 548f, 1016f, 1244f), clayDeep, turmeric)
    }

    private fun drawPremiumCard(canvas: Canvas, width: Int, height: Int, product: ClayProduct, story: Story) {
        drawBase(canvas, width, height, Color.rgb(43, 38, 34), Color.rgb(104, 56, 39))
        canvas.drawRoundRect(RectF(72f, 72f, 1008f, 1278f), 48f, 48f, paint(turmeric, Paint.Style.STROKE, 6f))
        drawProductMedallion(canvas, product, 540f, 312f, 350f, Color.argb(235, 255, 246, 220), turmeric)
        drawInfoCard(canvas, product, story, RectF(110f, 540f, 970f, 1235f), Color.WHITE, turmeric)
    }

    private fun drawFestivalCard(canvas: Canvas, width: Int, height: Int, product: ClayProduct, story: Story) {
        drawBase(canvas, width, height, Color.rgb(112, 44, 36), Color.rgb(228, 149, 63))
        for (i in 0 until 14) {
            canvas.drawCircle((80 + i * 75).toFloat(), 105f + (i % 2) * 35f, 18f, paint(if (i % 2 == 0) Color.rgb(255, 218, 112) else Color.rgb(255, 245, 214)))
        }
        drawProductMedallion(canvas, product, 540f, 328f, 360f, Color.argb(230, 255, 241, 210), Color.rgb(255, 220, 120))
        drawInfoCard(canvas, product, story, RectF(70f, 545f, 1010f, 1248f), Color.WHITE, Color.rgb(255, 220, 120))
    }

    private fun drawMinimalCard(canvas: Canvas, width: Int, height: Int, product: ClayProduct, story: Story) {
        drawBase(canvas, width, height, Color.rgb(253, 250, 242), Color.rgb(244, 237, 222))
        canvas.drawRoundRect(RectF(80f, 80f, 1000f, 1250f), 26f, 26f, paint(Color.rgb(178, 143, 92), Paint.Style.STROKE, 3f))
        drawProductMedallion(canvas, product, 540f, 308f, 310f, Color.rgb(255, 251, 242), indigo)
        drawInfoCard(canvas, product, story, RectF(112f, 530f, 968f, 1238f), clayDeep, indigo)
    }

    private fun drawBase(canvas: Canvas, width: Int, height: Int, top: Int, bottom: Int) {
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), top, bottom, Shader.TileMode.CLAMP)
        })
        drawTraditionalTexture(canvas, width, height)
    }

    private fun drawInfoCard(canvas: Canvas, product: ClayProduct, story: Story, card: RectF, titleColor: Int, accent: Int) {
        val lightCard = titleColor != Color.WHITE
        canvas.drawRoundRect(card, 34f, 34f, paint(if (lightCard) Color.argb(244, 255, 252, 244) else Color.argb(204, 34, 30, 27)))
        canvas.drawRoundRect(card, 34f, 34f, paint(accent, Paint.Style.STROKE, 5f))
        val x = card.left + 38f
        val maxWidth = (card.width() - 76f).toInt()
        drawText(canvas, product.name, x, card.top + 76f, 58f, titleColor, true, maxWidth)
        val bodyColor = if (lightCard) Color.rgb(64, 52, 43) else Color.rgb(255, 238, 210)
        canvas.drawLine(x, card.top + 118f, card.right - 38f, card.top + 118f, paint(accent, Paint.Style.STROKE, 4f))
        drawWrappedLines(canvas, story.heading, x, card.top + 174f, 34f, titleColor, maxWidth, 1.24f, true, 2)
        val bodyStart = card.top + 288f
        val highlightRect = RectF(x, bodyStart, card.right - 38f, bodyStart + 108f)
        canvas.drawRoundRect(highlightRect, 24f, 24f, paint(if (lightCard) Color.rgb(255, 238, 198) else Color.argb(78, 255, 255, 255)))
        drawWrappedLines(canvas, story.highlight, x + 26f, bodyStart + 42f, 30f, if (lightCard) clayDeep else Color.WHITE, (highlightRect.width() - 52f).toInt(), 1.18f, true, 2)
        drawWrappedLines(canvas, story.body, x, bodyStart + 150f, 29f, bodyColor, maxWidth, 1.30f, false, 4)
        val makerY = card.bottom - 166f
        canvas.drawRoundRect(RectF(x, makerY, card.right - 38f, makerY + 128f), 24f, 24f, paint(if (lightCard) Color.rgb(249, 232, 198) else Color.argb(96, 255, 255, 255)))
        val name = getInputText(::artisanName, "Smt. Lakshmi Kumbara")
        val village = getInputText(::artisanVillage, "Mysuru clay craft, Karnataka")
        val phone = getInputText(::artisanPhone, "+91 98765 43210")
        drawText(canvas, "Meet the Maker", x + 28f, makerY + 42f, 28f, titleColor, true, (card.width() - 132f).toInt())
        drawWrappedLines(canvas, "$name | $village", x + 28f, makerY + 80f, 23f, bodyColor, (card.width() - 132f).toInt(), 1.12f, false, 1)
        drawText(canvas, phone, x + 28f, makerY + 114f, 25f, accent, true, (card.width() - 132f).toInt())
        drawWrappedLines(canvas, story.cta, card.left + 36f, card.bottom + 58f, 29f, if (lightCard) clayDeep else Color.WHITE, maxWidth, 1.12f, true, 1)
    }

    private fun drawTraditionalTexture(canvas: Canvas, width: Int, height: Int) {
        val p = paint(Color.argb(42, 106, 52, 38), Paint.Style.STROKE, 4f)
        for (x in -120..width step 120) {
            canvas.drawArc(RectF(x.toFloat(), 24f, x + 130f, 154f), 0f, 180f, false, p)
            canvas.drawArc(RectF(x.toFloat(), height - 154f, x + 130f, height - 24f), 180f, 180f, false, p)
        }
        p.color = Color.argb(34, 63, 107, 75)
        for (y in 650..1180 step 115) canvas.drawLine(80f, y.toFloat(), 1000f, (y + 28).toFloat(), p)
    }

    private fun drawMandala(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
        val p = paint(Color.argb(88, 215, 154, 43), Paint.Style.STROKE, 4f)
        for (r in 60..radius.toInt() step 45) canvas.drawCircle(cx, cy, r.toFloat(), p)
        for (i in 0 until 16) {
            val angle = Math.toRadians((i * 22.5).toDouble())
            canvas.drawLine(cx, cy, cx + (radius * cos(angle)).toFloat(), cy + (radius * sin(angle)).toFloat(), p)
        }
    }

    private fun drawProductArt(canvas: Canvas, product: ClayProduct, bounds: Rect) {
        val drawable = resources.getDrawable(product.imageRes, theme)
        drawable.bounds = bounds
        drawable.draw(canvas)
    }

    private fun drawProductMedallion(canvas: Canvas, product: ClayProduct, cx: Float, cy: Float, size: Float, fill: Int, accent: Int) {
        val radius = size / 2f
        canvas.drawCircle(cx + 8f, cy + 12f, radius + 8f, paint(Color.argb(28, 54, 42, 34)))
        canvas.drawCircle(cx, cy, radius, paint(fill))
        canvas.drawCircle(cx, cy, radius, paint(accent, Paint.Style.STROKE, 7f))
        drawMandala(canvas, cx, cy, radius * 0.82f)
        val inset = (size * 0.14f).toInt()
        val rect = Rect(
            (cx - radius).toInt() + inset,
            (cy - radius).toInt() + inset,
            (cx + radius).toInt() - inset,
            (cy + radius).toInt() - inset
        )
        drawProductArt(canvas, product, rect)
    }

    private fun drawText(canvas: Canvas, text: String, x: Float, y: Float, size: Float, color: Int, bold: Boolean, width: Int) {
        drawWrapped(canvas, text, x, y, size, color, width, 1.18f, bold)
    }

    private fun drawWrapped(canvas: Canvas, text: String, x: Float, y: Float, size: Float, color: Int, width: Int, spacing: Float, bold: Boolean = false): Float {
        val p = paint(color).apply {
            textSize = size
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        var currentY = y
        text.split("\n").forEach { paragraph ->
            var line = ""
            paragraph.split(" ").forEach { word ->
                val candidate = if (line.isBlank()) word else "$line $word"
                if (p.measureText(candidate) > width && line.isNotBlank()) {
                    canvas.drawText(line, x, currentY, p)
                    currentY += size * spacing
                    line = word
                } else {
                    line = candidate
                }
            }
            if (line.isNotBlank()) {
                canvas.drawText(line, x, currentY, p)
                currentY += size * spacing
            }
            currentY += size * 0.16f
        }
        return currentY
    }

    private fun drawWrappedLines(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        size: Float,
        color: Int,
        width: Int,
        spacing: Float,
        bold: Boolean,
        maxLines: Int
    ): Float {
        val p = paint(color).apply {
            textSize = size
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var line = ""
        for (word in words) {
            val candidate = if (line.isBlank()) word else "$line $word"
            if (p.measureText(candidate) > width && line.isNotBlank()) {
                lines.add(line)
                line = word
                if (lines.size == maxLines) break
            } else {
                line = candidate
            }
        }
        if (lines.size < maxLines && line.isNotBlank()) lines.add(line)
        var currentY = y
        lines.take(maxLines).forEach { drawn ->
            canvas.drawText(drawn, x, currentY, p)
            currentY += size * spacing
        }
        return currentY
    }

    private fun shareLatestCard(product: ClayProduct, whatsappStatus: Boolean) {
        val card = latestCard ?: createBenefitCard(product, currentStory, selectedTemplate)
        val shareDir = File(cacheDir, "shared_cards").apply { mkdirs() }
        val outFile = File(shareDir, "kumbara_kala_${product.id}_${selectedTemplate.name.lowercase()}.png")
        FileOutputStream(outFile).use { stream -> card.compress(Bitmap.CompressFormat.PNG, 100, stream) }
        val uri: Uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", outFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Kumbara-Kala ${selectedTemplate.label} card for ${product.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (whatsappStatus) {
                setPackage("com.whatsapp")
                putExtra("jid", "status@broadcast")
            }
        }
        try {
            if (whatsappStatus) startActivity(intent) else startActivity(Intent.createChooser(intent, "Share Kumbara-Kala card"))
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent.createChooser(intent.apply { setPackage(null) }, "Share Kumbara-Kala card"))
        }
    }

    private fun swapScreen(view: View, firstLaunch: Boolean) {
        rootHost.removeAllViews()
        rootHost.addView(view)
        view.alpha = 0f
        view.translationY = if (firstLaunch) dp(18).toFloat() else dp(28).toFloat()
        view.animate().alpha(1f).translationY(0f).setDuration(if (firstLaunch) 420 else 260).setInterpolator(DecelerateInterpolator()).start()
    }

    private fun sectionHeader(title: String, subtitle: String): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(22), 0, dp(9))
            addView(TextView(context).apply {
                text = title
                textSize = 20f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(clayDeep)
            })
            addView(TextView(context).apply {
                text = subtitle
                textSize = 13.5f
                setTextColor(Color.rgb(99, 84, 70))
                setLineSpacing(2f, 1.05f)
            })
        }
    }

    private fun label(value: String): View = TextView(this).apply {
        text = value
        textSize = 12f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(leaf)
        setPadding(0, dp(8), 0, 0)
    }

    private fun input(hintText: String, value: String): EditText {
        return EditText(this).apply {
            hint = value
            setText(value)
            setSingleLine(true)
            textSize = 15f
            setTextColor(clayDeep)
            setHintTextColor(Color.rgb(128, 99, 81))
            backgroundTintList = ColorStateList.valueOf(clay)
            contentDescription = hintText
            setPadding(0, dp(2), 0, dp(8))
        }
    }

    private fun TextView.bodyText(): TextView = apply {
        textSize = 14.5f
        setTextColor(Color.rgb(76, 62, 52))
        setLineSpacing(4f, 1.08f)
    }

    private fun LinearLayout.cardStyle(radius: Int = 20, color: Int = Color.rgb(255, 252, 244)): LinearLayout = apply {
        background = rounded(color, radius)
        setPadding(dp(14), dp(14), dp(14), dp(14))
        elevation = dp(2).toFloat()
    }

    private fun actionButton(label: String, color: Int, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 13f
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(color, 16)
            setOnClickListener {
                it.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).withEndAction {
                    it.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                }.start()
                onClick()
                if (label.contains("Generate")) Toast.makeText(this@MainActivity, "Fresh card generated", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun pillButton(label: String, selected: Boolean, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 13f
            isAllCaps = false
            setTextColor(if (selected) Color.WHITE else clayDeep)
            background = rounded(if (selected) clayDeep else Color.WHITE, 22, if (selected) clayDeep else turmeric)
            minWidth = dp(84)
            setOnClickListener { onClick() }
        }
    }

    private fun texturedRoot(): LinearLayout = TexturedLayout(this)

    private inner class TexturedLayout(context: Context) : LinearLayout(context) {
        private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(20, 92, 43, 31) }
        private val wave = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(26, 215, 154, 43)
            style = Paint.Style.STROKE
            strokeWidth = dp(2).toFloat()
        }
        private val mandala = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(32, 215, 154, 43)
            style = Paint.Style.STROKE
            strokeWidth = dp(1).toFloat()
        }
        init {
            setWillNotDraw(false)
            setBackgroundColor(paper)
        }
        override fun dispatchDraw(canvas: Canvas) {
            for (x in 0..width step dp(34)) {
                for (y in 0..height step dp(34)) canvas.drawCircle(x.toFloat(), y.toFloat(), 2.2f, dot)
            }
            for (y in dp(70)..height step dp(138)) {
                canvas.drawArc(RectF(dp(-40).toFloat(), y.toFloat(), width + dp(40).toFloat(), y + dp(90).toFloat()), 180f, 180f, false, wave)
            }
            drawBackgroundMandala(canvas, width - dp(54).toFloat(), dp(104).toFloat(), dp(46).toFloat())
            drawBackgroundMandala(canvas, dp(52).toFloat(), height - dp(120).toFloat(), dp(42).toFloat())
            super.dispatchDraw(canvas)
        }

        private fun drawBackgroundMandala(canvas: Canvas, cx: Float, cy: Float, radius: Float) {
            for (r in 14..radius.toInt() step 12) canvas.drawCircle(cx, cy, r.toFloat(), mandala)
            for (i in 0 until 12) {
                val angle = Math.toRadians((i * 30).toDouble())
                canvas.drawLine(cx, cy, cx + (radius * cos(angle)).toFloat(), cy + (radius * sin(angle)).toFloat(), mandala)
            }
        }
    }

    private fun rounded(color: Int, radius: Int, stroke: Int? = null): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            stroke?.let { setStroke(dp(1), it) }
        }
    }

    private fun roundedGradient(start: Int, end: Int, radius: Int): GradientDrawable {
        return GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(start, end)).apply {
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun selectableBorderless() = obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackgroundBorderless)).let {
        val drawable = it.getDrawable(0)
        it.recycle()
        drawable
    }

    private fun paint(color: Int, style: Paint.Style = Paint.Style.FILL, stroke: Float = 1f): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.style = style
            strokeWidth = stroke
        }
    }

    private fun getInputText(ref: () -> EditText, fallback: String): String = try {
        ref().text.toString().ifBlank { fallback }
    } catch (_: Exception) {
        fallback
    }
    private fun currentTextOrDefault(ref: () -> EditText, fallback: String): String = getInputText(ref, fallback)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    sealed class Screen {
        object Home : Screen()
        data class ProductDetail(val productId: String) : Screen()
    }

    enum class CardTemplate(val label: String) {
        Museum("Museum"),
        Wellness("Wellness"),
        Eco("Eco Impact"),
        Heritage("Heritage"),
        Premium("Premium"),
        Festival("Festival"),
        Minimal("Minimal")
    }

    enum class SaleLanguage(val label: String) {
        English("English"),
        Hindi("Hindi"),
        Kannada("Kannada"),
        Telugu("Telugu"),
        Tamil("Tamil"),
        Malayalam("Malayalam"),
        Bengali("Bengali"),
        Punjabi("Punjabi"),
        Marathi("Marathi")
    }

    data class ClayProduct(val id: String, val name: String, val shortBenefit: String, val detail: String, val imageRes: Int, val benefits: List<String>)
    data class Story(val badge: String, val heading: String, val highlight: String, val body: String, val cta: String)

    object StoryGenerator {
        fun generate(product: ClayProduct, template: CardTemplate, language: SaleLanguage, iteration: Int): Story {
            val benefit = product.benefits[iteration % product.benefits.size]
            val headings = headingOptions(template, language)
            val highlights = highlightOptions(product, language)
            val heading = headings[(iteration + template.ordinal) % headings.size]
            val highlight = highlights[(iteration + language.ordinal) % highlights.size]
            return Story(badge(template, language), heading, highlight, bodyLine(benefit, template, language), cta(template, language))
        }

        private fun headingOptions(template: CardTemplate, language: SaleLanguage): List<String> {
            if (language != SaleLanguage.English) return when (language) {
                SaleLanguage.Hindi -> listOf("स्वस्थ घरों के लिए मिट्टी की कला", "परंपरा और प्रकृति का सुंदर चुनाव")
                SaleLanguage.Kannada -> listOf("ಆರೋಗ್ಯಕರ ಮನೆಗೆ ಮಣ್ಣಿನ ಕಲೆ", "ಪರಂಪರೆ ಮತ್ತು ಪ್ರಕೃತಿಯ ಸುಂದರ ಆಯ್ಕೆ")
                SaleLanguage.Telugu -> listOf("ఆరోగ్యమైన ఇంటికి మట్టి కళ", "సంప్రదాయం మరియు ప్రకృతಿಯ ఎంపిక")
                SaleLanguage.Tamil -> listOf("ஆரோக்கியமான வீட்டிற்கு மண் கலை", "பாரம்பரியம் மற்றும் இயற்கையின் தேர்வு")
                SaleLanguage.Malayalam -> listOf("ആരോഗ്യകരമായ വീട്ടിലേക്ക് മൺകല", "പാരമ്പര്യവും പ്രകൃതിയും ചേർന്ന തിരഞ്ഞെടുപ്പ്")
                SaleLanguage.Bengali -> listOf("স্বাস্থ্যকর ঘরের জন্য মাটির শিল্প", "ঐতিহ্য ও প্রকৃতির সুন্দর পছন্দ")
                SaleLanguage.Punjabi -> listOf("ਸਿਹਤਮੰਦ ਘਰ ਲਈ ਮਿੱਟੀ ਕਲਾ", "ਰਿਵਾਇਤ ਅਤੇ ਕੁਦਰਤ ਦੀ ਸੋਹਣੀ ਚੋਣ")
                SaleLanguage.Marathi -> listOf("आरोग्यदायी घरासाठी माती कला", "परंपरा आणि निसर्गाचा सुंदर पर्याय")
                SaleLanguage.English -> listOf("Handmade clay for healthier everyday living")
            }
            return when (template) {
                CardTemplate.Museum -> listOf("A gallery-worthy clay story for modern buyers", "Handmade heritage, presented like a premium label", "Traditional craft with a clear customer promise")
                CardTemplate.Wellness -> listOf("Handmade clay for healthier everyday living", "Natural clay wisdom for modern homes", "A gentle earth-made choice for your kitchen")
                CardTemplate.Eco -> listOf("Replace plastic with a product that returns to earth", "Low-waste living begins with handmade clay", "A simple eco switch with a village story")
                CardTemplate.Heritage -> listOf("Crafted by hands that keep heritage alive", "Every curve carries a potter's tradition", "Village craft shaped for today's homes")
                CardTemplate.Premium -> listOf("Premium earthenware with a purpose", "Designed by tradition, valued by modern buyers", "A beautiful clay product with a real story")
                CardTemplate.Festival -> listOf("A festive clay piece with handmade warmth", "Celebrate with earth, light, and local craft", "Traditional beauty for meaningful gifting")
                CardTemplate.Minimal -> listOf("Simple clay. Honest benefit. Real craft.", "A clean product story for conscious buyers", "Essential earthenware with everyday value")
            }
        }

        private fun highlightOptions(product: ClayProduct, language: SaleLanguage): List<String> {
            if (language != SaleLanguage.English) return when (language) {
                SaleLanguage.Hindi -> listOf("मुख्य लाभ: प्राकृतिक और सुरक्षित")
                SaleLanguage.Kannada -> listOf("ಮುಖ್ಯ ಲಾಭ: ಸಹಜ ಮತ್ತು ಸುರಕ್ಷಿತ")
                SaleLanguage.Telugu -> listOf("ప్రధాన లాభం: సహజం మరియు సురక్షితం")
                SaleLanguage.Tamil -> listOf("முக்கிய நன்மை: இயற்கை மற்றும் பாதுகாப்பு")
                SaleLanguage.Malayalam -> listOf("പ്രധാന ഗുണം: സ്വാഭാവികവും സുരക്ഷിതവും")
                SaleLanguage.Bengali -> listOf("মূল উপকার: প্রাকৃতিক ও নিরাপদ")
                SaleLanguage.Punjabi -> listOf("ਮੁੱਖ ਲਾਭ: ਕੁਦਰਤੀ ਅਤੇ ਸੁਰੱਖਿਅਤ")
                SaleLanguage.Marathi -> listOf("मुख्य फायदा: नैसर्गिक आणि सुरक्षित")
                SaleLanguage.English -> listOf()
            }
            return when (product.id) {
                "curd_pot" -> listOf("Supports slow, balanced fermentation", "Keeps curd naturally cool", "No plastic contact with food")
                "diya" -> listOf("Plastic-free festive lighting", "Earth-made celebration decor", "Every diya supports a local maker")
                "water_pot" -> listOf("Natural evaporative cooling", "Zero electricity hydration", "A practical plastic-bottle alternative")
                else -> listOf("Slow, even heat for richer cooking", "A coating-free kitchen switch", "Traditional cookware for modern homes")
            }
        }

        private fun bodyLine(benefit: String, template: CardTemplate, language: SaleLanguage): String {
            if (language != SaleLanguage.English) return when (language) {
                SaleLanguage.Hindi -> "ग्राहकों को मिट्टी के स्वास्थ्य और पर्यावरण लाभ बताएं।"
                SaleLanguage.Kannada -> "ಗ್ರಾಹಕರಿಗೆ ಮಣ್ಣಿನ ಆರೋಗ್ಯ ಮತ್ತು ಪರಿಸರ ಲಾಭ ತಿಳಿಸಿ."
                SaleLanguage.Telugu -> "మట్టి ఆరోగ్య మరియు పర్యావరణ లాభాలను తెలియజేయండి."
                SaleLanguage.Tamil -> "மண் பொருளின் ஆரோக்கிய மற்றும் சூழல் நன்மைகளை பகிருங்கள்."
                SaleLanguage.Malayalam -> "മണ്ണിന്റെ ആരോഗ്യവും പരിസ്ഥിതി ഗുണങ്ങളും പങ്കിടൂ."
                SaleLanguage.Bengali -> "মাটির স্বাস্থ্য ও পরিবেশগত উপকারিতা জানান।"
                SaleLanguage.Punjabi -> "ਮਿੱਟੀ ਦੇ ਸਿਹਤ ਅਤੇ ਵਾਤਾਵਰਣ ਲਾਭ ਦੱਸੋ।"
                SaleLanguage.Marathi -> "मातीचे आरोग्य आणि पर्यावरण फायदे सांगा."
                SaleLanguage.English -> benefit
            }
            val closer = when (template) {
                CardTemplate.Eco -> "Every purchase reduces plastic dependence and keeps local pottery wheels moving."
                CardTemplate.Heritage -> "Buying this product supports artisan families and keeps regional craft visible."
                CardTemplate.Premium -> "Use this story card as a trust-building label for direct customer marketing."
                CardTemplate.Festival -> "Share it as a warm festive product story for gifting and celebration."
                CardTemplate.Minimal -> "A clean message helps buyers understand the value in seconds."
                else -> "Share this with customers who care about food, family, and natural materials."
            }
            return "$benefit $closer"
        }

        private fun cta(template: CardTemplate, language: SaleLanguage): String {
            if (language != SaleLanguage.English) return when (language) {
                SaleLanguage.Hindi -> "मिट्टी चुनें। कारीगरों का साथ दें।"
                SaleLanguage.Kannada -> "ಮಣ್ಣನ್ನು ಆರಿಸಿ. ಕಲೆಗಾರರನ್ನು ಬೆಂಬಲಿಸಿ."
                SaleLanguage.Telugu -> "మట్టిని ఎంచుకోండి. కళాకారులను ఆదరించండి."
                SaleLanguage.Tamil -> "மண்ணைத் தேர்ந்தெடுங்கள். கைவினையை ஆதரியுங்கள்."
                SaleLanguage.Malayalam -> "മണ്ണിനെ തിരഞ്ഞെടുക്കൂ. കലാകാരരെ പിന്തുണയ്ക്കൂ."
                SaleLanguage.Bengali -> "মাটি বেছে নিন। কারিগরদের পাশে থাকুন।"
                SaleLanguage.Punjabi -> "ਮਿੱਟੀ ਚੁਣੋ। ਕਾਰੀਗਰਾਂ ਦਾ ਸਾਥ ਦਿਓ।"
                SaleLanguage.Marathi -> "माती निवडा. कारागिरांना साथ द्या."
                SaleLanguage.English -> ""
            }
            return when (template) {
                CardTemplate.Eco -> "Switch to clay. Reduce plastic."
                CardTemplate.Heritage -> "Support handmade Indian craft."
                CardTemplate.Premium -> "Bring home authentic earthenware."
                CardTemplate.Festival -> "Celebrate with handmade clay."
                CardTemplate.Minimal -> "Simple. Natural. Handmade."
                else -> "Choose clay. Choose natural living."
            }
        }

        private fun badge(template: CardTemplate, language: SaleLanguage): String {
            if (language != SaleLanguage.English) return language.label
            return when (template) {
                CardTemplate.Museum -> "Gallery Story"
                CardTemplate.Wellness -> "Wellness"
                CardTemplate.Eco -> "Eco Impact"
                CardTemplate.Heritage -> "Heritage"
                CardTemplate.Premium -> "Premium Story"
                CardTemplate.Festival -> "Festival"
                CardTemplate.Minimal -> "Minimal"
            }
        }
    }

    companion object {
        val products = listOf(
            ClayProduct(
                id = "curd_pot",
                name = "Curd Pot",
                shortBenefit = "Balanced fermentation",
                detail = "Traditional clay curd pots support slow natural cooling and gentle fermentation, making them ideal for homes that value fresh food and traditional kitchen practices.",
                imageRes = R.drawable.img_curd_pot,
                benefits = listOf(
                    "Porous clay allows mild air circulation, helping curd set with a rich texture and balanced taste.",
                    "Clay remains naturally cool, reducing heat stress on fermented food without plastic contact.",
                    "Unglazed earthenware avoids synthetic coatings and keeps food closer to nature."
                )
            ),
            ClayProduct(
                id = "diya",
                name = "Festival Diya",
                shortBenefit = "Plastic-free celebration",
                detail = "Handmade lamps bring local craft into festivals, daily prayer spaces, gifting, and decor while replacing disposable plastic decorations.",
                imageRes = R.drawable.img_diya,
                benefits = listOf(
                    "Clay diyas return safely to the earth and replace single-use decorative plastics.",
                    "Each diya carries the maker's handprint, turning a festival purchase into heritage support.",
                    "Natural clay lamps use simple materials and create a warmer traditional festive glow."
                )
            ),
            ClayProduct(
                id = "water_pot",
                name = "Water Matka",
                shortBenefit = "Natural cooling",
                detail = "The matka cools water through evaporation, offering a low-energy and traditional alternative to refrigerator-dependent hydration.",
                imageRes = R.drawable.img_water_pot,
                benefits = listOf(
                    "Tiny pores in clay support evaporative cooling, keeping drinking water pleasantly cool.",
                    "A matka uses no electricity, making it a low-carbon alternative for everyday hydration.",
                    "Storing water in clay avoids plastic bottles and keeps the serving experience traditional."
                )
            ),
            ClayProduct(
                id = "cookware",
                name = "Clay Cookware",
                shortBenefit = "Slow, even cooking",
                detail = "Clay cookware distributes heat slowly, helping food cook gently with aroma, texture, and a more traditional serving experience.",
                imageRes = R.drawable.img_cookware,
                benefits = listOf(
                    "Slow heat release helps dals, curries, and rice cook evenly while preserving aroma.",
                    "Clay cooking reduces dependence on coated synthetic cookware in everyday kitchens.",
                    "Earthen cookware connects modern meals to traditional low-waste cooking practices."
                )
            )
        )
    }
}
