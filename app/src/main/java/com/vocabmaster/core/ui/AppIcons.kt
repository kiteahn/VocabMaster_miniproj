package com.vocabmaster.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Bo vector icon chuan Lucide (net 2dp bo tron) dong bo 100% voi thiet ke Google AI Studio.
 * Khong can them dependency ben ngoai.
 */
object LucideIcons {
    private val StrokeBrush = SolidColor(Color.Black)

    private fun strokeIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()

    private fun ImageVector.Builder.strokePath(
        strokeWidth: Float = 2f,
        fill: SolidColor? = null,
        builder: PathBuilder.() -> Unit
    ) {
        path(
            fill = fill,
            stroke = StrokeBrush,
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathFillType = PathFillType.NonZero,
            pathBuilder = builder
        )
    }

    val Volume2: ImageVector by lazy {
        strokeIcon("Volume2") {
            strokePath {
                moveTo(11f, 5f); lineTo(6f, 9f); lineTo(2f, 9f); lineTo(2f, 15f); lineTo(6f, 15f); lineTo(11f, 19f); close()
                moveTo(15.54f, 8.46f); curveTo(16.48f, 9.4f, 17f, 10.67f, 17f, 12f); curveTo(17f, 13.33f, 16.48f, 14.6f, 15.54f, 15.54f)
                moveTo(19.07f, 4.93f); curveTo(20.95f, 6.81f, 22f, 9.35f, 22f, 12f); curveTo(22f, 14.65f, 20.95f, 17.19f, 19.07f, 19.07f)
            }
        }
    }

    val Edit2: ImageVector by lazy {
        strokeIcon("Edit2") {
            strokePath {
                moveTo(17f, 3f); curveTo(18.1f, 1.9f, 19.9f, 1.9f, 21f, 3f); curveTo(22.1f, 4.1f, 22.1f, 5.9f, 21f, 7f)
                lineTo(7.5f, 20.5f); lineTo(2f, 22f); lineTo(3.5f, 16.5f); close()
            }
        }
    }

    val Trash2: ImageVector by lazy {
        strokeIcon("Trash2") {
            strokePath {
                moveTo(3f, 6f); lineTo(21f, 6f)
                moveTo(19f, 6f); lineTo(19f, 20f); curveTo(19f, 21.1f, 18.1f, 22f, 17f, 22f); lineTo(7f, 22f); curveTo(5.9f, 22f, 5f, 21.1f, 5f, 20f); lineTo(5f, 6f)
                moveTo(8f, 6f); lineTo(8f, 4f); curveTo(8f, 2.9f, 8.9f, 2f, 10f, 2f); lineTo(14f, 2f); curveTo(15.1f, 2f, 16f, 2.9f, 16f, 4f); lineTo(16f, 6f)
                moveTo(10f, 11f); lineTo(10f, 17f)
                moveTo(14f, 11f); lineTo(14f, 17f)
            }
        }
    }

    val Share2: ImageVector by lazy {
        strokeIcon("Share2") {
            strokePath {
                moveTo(21f, 5f); curveTo(21f, 6.66f, 19.66f, 8f, 18f, 8f); curveTo(16.34f, 8f, 15f, 6.66f, 15f, 5f); curveTo(15f, 3.34f, 16.34f, 2f, 18f, 2f); curveTo(19.66f, 2f, 21f, 3.34f, 21f, 5f); close()
                moveTo(9f, 12f); curveTo(9f, 13.66f, 7.66f, 15f, 6f, 15f); curveTo(4.34f, 15f, 3f, 13.66f, 3f, 12f); curveTo(3f, 10.34f, 4.34f, 9f, 6f, 9f); curveTo(7.66f, 9f, 9f, 10.34f, 9f, 12f); close()
                moveTo(21f, 19f); curveTo(21f, 20.66f, 19.66f, 22f, 18f, 22f); curveTo(16.34f, 22f, 15f, 20.66f, 15f, 19f); curveTo(15f, 17.34f, 16.34f, 16f, 18f, 16f); curveTo(19.66f, 16f, 21f, 17.34f, 21f, 19f); close()
                moveTo(8.59f, 13.51f); lineTo(15.42f, 17.49f)
                moveTo(15.41f, 6.51f); lineTo(8.59f, 10.49f)
            }
        }
    }

    val ExternalLink: ImageVector by lazy {
        strokeIcon("ExternalLink") {
            strokePath {
                moveTo(15f, 3f); lineTo(21f, 3f); lineTo(21f, 9f)
                moveTo(10f, 14f); lineTo(21f, 3f)
                moveTo(18f, 13f); lineTo(18f, 19f); curveTo(18f, 20.1f, 17.1f, 21f, 16f, 21f); lineTo(5f, 21f); curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f); lineTo(3f, 8f); curveTo(3f, 6.9f, 3.9f, 6f, 5f, 6f); lineTo(11f, 6f)
            }
        }
    }

    val StarOutline: ImageVector by lazy {
        strokeIcon("StarOutline") {
            strokePath {
                moveTo(12f, 2f); lineTo(15.09f, 8.26f); lineTo(22f, 9.27f); lineTo(17f, 14.14f); lineTo(18.18f, 21.02f)
                lineTo(12f, 17.77f); lineTo(5.82f, 21.02f); lineTo(7f, 14.14f); lineTo(2f, 9.27f); lineTo(8.91f, 8.26f); close()
            }
        }
    }

    val StarFilled: ImageVector by lazy {
        strokeIcon("StarFilled") {
            strokePath(fill = StrokeBrush) {
                moveTo(12f, 2f); lineTo(15.09f, 8.26f); lineTo(22f, 9.27f); lineTo(17f, 14.14f); lineTo(18.18f, 21.02f)
                lineTo(12f, 17.77f); lineTo(5.82f, 21.02f); lineTo(7f, 14.14f); lineTo(2f, 9.27f); lineTo(8.91f, 8.26f); close()
            }
        }
    }

    val CheckCircle2: ImageVector by lazy {
        strokeIcon("CheckCircle2") {
            strokePath {
                moveTo(22f, 12f); curveTo(22f, 17.52f, 17.52f, 22f, 12f, 22f); curveTo(6.48f, 22f, 2f, 17.52f, 2f, 12f); curveTo(2f, 6.48f, 6.48f, 2f, 12f, 2f); curveTo(17.52f, 2f, 22f, 6.48f, 22f, 12f); close()
                moveTo(9f, 12f); lineTo(11f, 14f); lineTo(15f, 10f)
            }
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check") {
            strokePath(strokeWidth = 2.4f) {
                moveTo(20f, 6f); lineTo(9f, 17f); lineTo(4f, 12f)
            }
        }
    }

    val XCircle: ImageVector by lazy {
        strokeIcon("XCircle") {
            strokePath {
                moveTo(22f, 12f); curveTo(22f, 17.52f, 17.52f, 22f, 12f, 22f); curveTo(6.48f, 22f, 2f, 17.52f, 2f, 12f); curveTo(2f, 6.48f, 6.48f, 2f, 12f, 2f); curveTo(17.52f, 2f, 22f, 6.48f, 22f, 12f); close()
                moveTo(15f, 9f); lineTo(9f, 15f)
                moveTo(9f, 9f); lineTo(15f, 15f)
            }
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("Search") {
            strokePath {
                moveTo(19f, 11f); curveTo(19f, 15.42f, 15.42f, 19f, 11f, 19f); curveTo(6.58f, 19f, 3f, 15.42f, 3f, 11f); curveTo(3f, 6.58f, 6.58f, 3f, 11f, 3f); curveTo(15.42f, 3f, 19f, 6.58f, 19f, 11f); close()
                moveTo(21f, 21f); lineTo(16.65f, 16.65f)
            }
        }
    }

    val XClose: ImageVector by lazy {
        strokeIcon("XClose") {
            strokePath {
                moveTo(18f, 6f); lineTo(6f, 18f)
                moveTo(6f, 6f); lineTo(18f, 18f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        strokeIcon("Plus") {
            strokePath(strokeWidth = 2.5f) {
                moveTo(5f, 12f); lineTo(19f, 12f)
                moveTo(12f, 5f); lineTo(12f, 19f)
            }
        }
    }

    val Flame: ImageVector by lazy {
        strokeIcon("Flame") {
            strokePath(fill = StrokeBrush) {
                // Classic Lucide flame silhouette using cubic curves
                moveTo(12f, 2f)
                curveTo(14.5f, 5.2f, 18.8f, 8.1f, 18.8f, 13.2f)
                curveTo(18.8f, 17.6f, 15.8f, 21f, 12f, 21f)
                curveTo(8.2f, 21f, 5.2f, 17.6f, 5.2f, 13.2f)
                curveTo(5.2f, 10.7f, 6.4f, 8.6f, 7.8f, 7.2f)
                curveTo(7.5f, 9.2f, 8.4f, 10.8f, 9.6f, 11.4f)
                curveTo(9.2f, 8.6f, 10.3f, 4.9f, 12f, 2f)
                close()
            }
        }
    }

    val MoreVertical: ImageVector by lazy {
        strokeIcon("MoreVertical") {
            strokePath(fill = StrokeBrush) {
                moveTo(12f, 5.5f); curveTo(12.55f, 5.5f, 13f, 5.05f, 13f, 4.5f); curveTo(13f, 3.95f, 12.55f, 3.5f, 12f, 3.5f); curveTo(11.45f, 3.5f, 11f, 3.95f, 11f, 4.5f); curveTo(11f, 5.05f, 11.45f, 5.5f, 12f, 5.5f); close()
                moveTo(12f, 13f); curveTo(12.55f, 13f, 13f, 12.55f, 13f, 12f); curveTo(13f, 11.45f, 12.55f, 11f, 12f, 11f); curveTo(11.45f, 11f, 11f, 11.45f, 11f, 12f); curveTo(11f, 12.55f, 11.45f, 13f, 12f, 13f); close()
                moveTo(12f, 20.5f); curveTo(12.55f, 20.5f, 13f, 20.05f, 13f, 19.5f); curveTo(13f, 18.95f, 12.55f, 18.5f, 12f, 18.5f); curveTo(11.45f, 18.5f, 11f, 18.95f, 11f, 19.5f); curveTo(11f, 20.05f, 11.45f, 20.5f, 12f, 20.5f); close()
            }
        }
    }

    val Zap: ImageVector by lazy {
        strokeIcon("Zap") {
            strokePath(fill = StrokeBrush) {
                moveTo(13f, 2f); lineTo(3f, 14f); lineTo(12f, 14f); lineTo(11f, 22f); lineTo(21f, 10f); lineTo(12f, 10f); close()
            }
        }
    }

    val LogOut: ImageVector by lazy {
        strokeIcon("LogOut") {
            strokePath {
                moveTo(9f, 21f); lineTo(5f, 21f); curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f); lineTo(3f, 5f); curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f); lineTo(9f, 3f)
                moveTo(16f, 17f); lineTo(21f, 12f); lineTo(16f, 7f)
                moveTo(21f, 12f); lineTo(9f, 12f)
            }
        }
    }

    val LogIn: ImageVector by lazy {
        strokeIcon("LogIn") {
            strokePath {
                moveTo(15f, 3f); lineTo(19f, 3f); curveTo(20.1f, 3f, 21f, 3.9f, 21f, 5f); lineTo(21f, 19f); curveTo(21f, 20.1f, 20.1f, 21f, 19f, 21f); lineTo(15f, 21f)
                moveTo(10f, 17f); lineTo(15f, 12f); lineTo(10f, 7f)
                moveTo(15f, 12f); lineTo(3f, 12f)
            }
        }
    }

    val User: ImageVector by lazy {
        strokeIcon("User") {
            strokePath {
                moveTo(19f, 21f); lineTo(19f, 19f); curveTo(19f, 16.8f, 17.2f, 15f, 15f, 15f); lineTo(9f, 15f); curveTo(6.8f, 15f, 5f, 16.8f, 5f, 19f); lineTo(5f, 21f)
                moveTo(16f, 7f); curveTo(16f, 9.21f, 14.21f, 11f, 12f, 11f); curveTo(9.79f, 11f, 8f, 9.21f, 8f, 7f); curveTo(8f, 4.79f, 9.79f, 3f, 12f, 3f); curveTo(14.21f, 3f, 16f, 4.79f, 16f, 7f); close()
            }
        }
    }

    val UserPlus: ImageVector by lazy {
        strokeIcon("UserPlus") {
            strokePath {
                moveTo(16f, 21f); lineTo(16f, 19f); curveTo(16f, 16.8f, 14.2f, 15f, 12f, 15f); lineTo(6f, 15f); curveTo(3.8f, 15f, 2f, 16.8f, 2f, 19f); lineTo(2f, 21f)
                moveTo(13f, 7f); curveTo(13f, 9.21f, 11.21f, 11f, 9f, 11f); curveTo(6.79f, 11f, 5f, 9.21f, 5f, 7f); curveTo(5f, 4.79f, 6.79f, 3f, 9f, 3f); curveTo(11.21f, 3f, 13f, 4.79f, 13f, 7f); close()
                moveTo(19f, 8f); lineTo(19f, 14f)
                moveTo(22f, 11f); lineTo(16f, 11f)
            }
        }
    }

    val Lock: ImageVector by lazy {
        strokeIcon("Lock") {
            strokePath {
                moveTo(5f, 11f); lineTo(19f, 11f); curveTo(20.1f, 11f, 21f, 11.9f, 21f, 13f); lineTo(21f, 20f); curveTo(21f, 21.1f, 20.1f, 22f, 19f, 22f); lineTo(5f, 22f); curveTo(3.9f, 22f, 3f, 21.1f, 3f, 20f); lineTo(3f, 13f); curveTo(3f, 11.9f, 3.9f, 11f, 5f, 11f); close()
                moveTo(7f, 11f); lineTo(7f, 7f); curveTo(7f, 4.24f, 9.24f, 2f, 12f, 2f); curveTo(14.76f, 2f, 17f, 4.24f, 17f, 7f); lineTo(17f, 11f)
            }
        }
    }

    val KeyRound: ImageVector by lazy {
        strokeIcon("KeyRound") {
            strokePath {
                moveTo(2.58f, 17.41f); curveTo(2.21f, 17.79f, 2f, 18.3f, 2f, 18.83f); lineTo(2f, 21f); curveTo(2f, 21.55f, 2.45f, 22f, 3f, 22f)
                lineTo(6f, 22f); lineTo(6f, 20f); lineTo(8f, 20f); lineTo(8f, 18f); lineTo(10f, 18f); lineTo(11.3f, 16.7f)
                moveTo(19.5f, 8.5f); curveTo(19.5f, 11.54f, 17.04f, 14f, 14f, 14f); curveTo(10.96f, 14f, 8.5f, 11.54f, 8.5f, 8.5f); curveTo(8.5f, 5.46f, 10.96f, 3f, 14f, 3f); curveTo(17.04f, 3f, 19.5f, 5.46f, 19.5f, 8.5f); close()
            }
        }
    }

    val Eye: ImageVector by lazy {
        strokeIcon("Eye") {
            strokePath {
                moveTo(2f, 12f); curveTo(4.5f, 7.5f, 8f, 5f, 12f, 5f); curveTo(16f, 5f, 19.5f, 7.5f, 22f, 12f); curveTo(19.5f, 16.5f, 16f, 19f, 12f, 19f); curveTo(8f, 19f, 4.5f, 16.5f, 2f, 12f); close()
                moveTo(15f, 12f); curveTo(15f, 13.66f, 13.66f, 15f, 12f, 15f); curveTo(10.34f, 15f, 9f, 13.66f, 9f, 12f); curveTo(9f, 10.34f, 10.34f, 9f, 12f, 9f); curveTo(13.66f, 9f, 15f, 10.34f, 15f, 12f); close()
            }
        }
    }

    val EyeOff: ImageVector by lazy {
        strokeIcon("EyeOff") {
            strokePath {
                moveTo(9.88f, 9.88f); curveTo(9.34f, 10.42f, 9f, 11.17f, 9f, 12f); curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f); curveTo(12.83f, 15f, 13.58f, 14.66f, 14.12f, 14.12f)
                moveTo(10.73f, 5.08f); curveTo(11.15f, 5.03f, 11.57f, 5f, 12f, 5f); curveTo(16f, 5f, 19.5f, 7.5f, 22f, 12f); curveTo(21.2f, 13.4f, 20.2f, 14.7f, 19.1f, 15.8f)
                moveTo(6.61f, 6.61f); curveTo(4.7f, 8f, 3.1f, 9.9f, 2f, 12f); curveTo(4.5f, 16.5f, 8f, 19f, 12f, 19f); curveTo(13.9f, 19f, 15.6f, 18.4f, 17.2f, 17.3f)
                moveTo(2f, 2f); lineTo(22f, 22f)
            }
        }
    }

    val Database: ImageVector by lazy {
        strokeIcon("Database") {
            strokePath {
                moveTo(21f, 5f); curveTo(21f, 6.66f, 16.97f, 8f, 12f, 8f); curveTo(7.03f, 8f, 3f, 6.66f, 3f, 5f); curveTo(3f, 3.34f, 7.03f, 2f, 12f, 2f); curveTo(16.97f, 2f, 21f, 3.34f, 21f, 5f); close()
                moveTo(3f, 5f); lineTo(3f, 19f); curveTo(3f, 20.66f, 7.03f, 22f, 12f, 22f); curveTo(16.97f, 22f, 21f, 20.66f, 21f, 19f); lineTo(21f, 5f)
                moveTo(3f, 12f); curveTo(3f, 13.66f, 7.03f, 15f, 12f, 15f); curveTo(16.97f, 15f, 21f, 13.66f, 21f, 12f)
            }
        }
    }

    val ShieldCheck: ImageVector by lazy {
        strokeIcon("ShieldCheck") {
            strokePath {
                moveTo(20f, 13f); curveTo(20f, 18f, 16.5f, 20.5f, 12.34f, 21.95f); curveTo(12.12f, 22.02f, 11.88f, 22.02f, 11.66f, 21.95f)
                curveTo(7.5f, 20.5f, 4f, 18f, 4f, 13f); lineTo(4f, 6f); curveTo(4f, 5.45f, 4.45f, 5f, 5f, 5f)
                curveTo(7f, 5f, 9.5f, 3.8f, 11.24f, 2.28f); curveTo(11.68f, 1.9f, 12.32f, 1.9f, 12.76f, 2.28f)
                curveTo(14.51f, 3.81f, 17f, 5f, 19f, 5f); curveTo(19.55f, 5f, 20f, 5.45f, 20f, 6f); close()
                moveTo(9f, 12f); lineTo(11f, 14f); lineTo(15f, 10f)
            }
        }
    }

    val BookOpen: ImageVector by lazy {
        strokeIcon("BookOpen") {
            strokePath {
                moveTo(12f, 7f); lineTo(12f, 21f)
                moveTo(3f, 18f); curveTo(2.45f, 18f, 2f, 17.55f, 2f, 17f); lineTo(2f, 4f); curveTo(2f, 3.45f, 2.45f, 3f, 3f, 3f); lineTo(8f, 3f); curveTo(10.21f, 3f, 12f, 4.79f, 12f, 7f); curveTo(12f, 4.79f, 13.79f, 3f, 16f, 3f); lineTo(21f, 3f); curveTo(21.55f, 3f, 22f, 3.45f, 22f, 4f); lineTo(22f, 17f); curveTo(22f, 17.55f, 21.55f, 18f, 21f, 18f); lineTo(15f, 18f); curveTo(13.34f, 18f, 12f, 19.34f, 12f, 21f); curveTo(12f, 19.34f, 10.66f, 18f, 9f, 18f); close()
            }
        }
    }

    val HelpCircle: ImageVector by lazy {
        strokeIcon("HelpCircle") {
            strokePath {
                moveTo(22f, 12f); curveTo(22f, 17.52f, 17.52f, 22f, 12f, 22f); curveTo(6.48f, 22f, 2f, 17.52f, 2f, 12f); curveTo(2f, 6.48f, 6.48f, 2f, 12f, 2f); curveTo(17.52f, 2f, 22f, 6.48f, 22f, 12f); close()
                moveTo(9.09f, 9f); curveTo(9.6f, 7.6f, 11f, 6.8f, 12.4f, 7f); curveTo(13.9f, 7.2f, 15f, 8.5f, 15f, 10f); curveTo(15f, 12f, 12f, 12.5f, 12f, 14f)
                moveTo(12f, 17.5f); lineTo(12.01f, 17.5f)
            }
        }
    }

    val Layers: ImageVector by lazy {
        strokeIcon("Layers") {
            strokePath {
                moveTo(12f, 2f); lineTo(2f, 7f); lineTo(12f, 12f); lineTo(22f, 7f); close()
                moveTo(2f, 17f); lineTo(12f, 22f); lineTo(22f, 17f)
                moveTo(2f, 12f); lineTo(12f, 17f); lineTo(22f, 12f)
            }
        }
    }

    val BarChart3: ImageVector by lazy {
        strokeIcon("BarChart3") {
            strokePath {
                moveTo(3f, 3f); lineTo(3f, 21f); lineTo(21f, 21f)
                moveTo(18f, 17f); lineTo(18f, 9f)
                moveTo(13f, 17f); lineTo(13f, 5f)
                moveTo(8f, 17f); lineTo(8f, 14f)
            }
        }
    }

    val RotateCcw: ImageVector by lazy {
        strokeIcon("RotateCcw") {
            strokePath {
                moveTo(3f, 12f); curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f); curveTo(16.97f, 21f, 21f, 16.97f, 21f, 12f); curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f); curveTo(9.1f, 3f, 6.5f, 4.4f, 4.9f, 6.5f); lineTo(3f, 8.5f)
                moveTo(3f, 3f); lineTo(3f, 8.5f); lineTo(8.5f, 8.5f)
            }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        strokeIcon("ChevronLeft") {
            strokePath {
                moveTo(15f, 18f); lineTo(9f, 12f); lineTo(15f, 6f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokeIcon("ChevronRight") {
            strokePath {
                moveTo(9f, 18f); lineTo(15f, 12f); lineTo(9f, 6f)
            }
        }
    }

    val ArrowLeft: ImageVector by lazy {
        strokeIcon("ArrowLeft") {
            strokePath {
                moveTo(19f, 12f); lineTo(5f, 12f)
                moveTo(12f, 19f); lineTo(5f, 12f); lineTo(12f, 5f)
            }
        }
    }

    val ArrowRight: ImageVector by lazy {
        strokeIcon("ArrowRight") {
            strokePath {
                moveTo(5f, 12f); lineTo(19f, 12f)
                moveTo(12f, 5f); lineTo(19f, 12f); lineTo(12f, 19f)
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        strokeIcon("Sparkles") {
            strokePath {
                moveTo(12f, 3f); lineTo(13.8f, 8.2f); lineTo(19f, 10f); lineTo(13.8f, 11.8f); lineTo(12f, 17f); lineTo(10.2f, 11.8f); lineTo(5f, 10f); lineTo(10.2f, 8.2f); close()
                moveTo(19f, 16f); lineTo(19f, 20f)
                moveTo(17f, 18f); lineTo(21f, 18f)
            }
        }
    }

    val Award: ImageVector by lazy {
        strokeIcon("Award") {
            strokePath {
                moveTo(18f, 8f); curveTo(18f, 11.31f, 15.31f, 14f, 12f, 14f); curveTo(8.69f, 14f, 6f, 11.31f, 6f, 8f); curveTo(6f, 4.69f, 8.69f, 2f, 12f, 2f); curveTo(15.31f, 2f, 18f, 4.69f, 18f, 8f); close()
                moveTo(15.48f, 12.89f); lineTo(16.99f, 21.23f); curveTo(17.1f, 21.84f, 16.43f, 22.27f, 15.9f, 21.95f); lineTo(12.33f, 19.76f); curveTo(12.13f, 19.63f, 11.87f, 19.63f, 11.67f, 19.76f); lineTo(8.1f, 21.95f); curveTo(7.57f, 22.27f, 6.9f, 21.84f, 7.01f, 21.23f); lineTo(8.52f, 12.89f)
            }
        }
    }

    val Clock: ImageVector by lazy {
        strokeIcon("Clock") {
            strokePath {
                moveTo(22f, 12f); curveTo(22f, 17.52f, 17.52f, 22f, 12f, 22f); curveTo(6.48f, 22f, 2f, 17.52f, 2f, 12f); curveTo(2f, 6.48f, 6.48f, 2f, 12f, 2f); curveTo(17.52f, 2f, 22f, 6.48f, 22f, 12f); close()
                moveTo(12f, 6f); lineTo(12f, 12f); lineTo(16f, 14f)
            }
        }
    }

    val TrendingUp: ImageVector by lazy {
        strokeIcon("TrendingUp") {
            strokePath {
                moveTo(22f, 7f); lineTo(13.5f, 15.5f); lineTo(8.5f, 10.5f); lineTo(2f, 17f)
                moveTo(16f, 7f); lineTo(22f, 7f); lineTo(22f, 13f)
            }
        }
    }

    val Trophy: ImageVector by lazy {
        strokeIcon("Trophy") {
            strokePath {
                moveTo(6f, 9f); lineTo(4.5f, 9f); curveTo(3.12f, 9f, 2f, 7.88f, 2f, 6.5f); lineTo(2f, 5f); curveTo(2f, 4.45f, 2.45f, 4f, 3f, 4f); lineTo(6f, 4f)
                moveTo(18f, 9f); lineTo(19.5f, 9f); curveTo(20.88f, 9f, 22f, 7.88f, 22f, 6.5f); lineTo(22f, 5f); curveTo(22f, 4.45f, 21.55f, 4f, 21f, 4f); lineTo(18f, 4f)
                moveTo(4f, 22f); lineTo(20f, 22f)
                moveTo(10f, 14.66f); lineTo(10f, 17f); curveTo(10f, 17.55f, 9.53f, 17.98f, 9f, 18.14f); curveTo(7.84f, 18.51f, 7f, 19.6f, 7f, 20.9f); lineTo(7f, 22f)
                moveTo(14f, 14.66f); lineTo(14f, 17f); curveTo(14f, 17.55f, 14.47f, 17.98f, 15f, 18.14f); curveTo(16.16f, 18.51f, 17f, 19.6f, 17f, 20.9f); lineTo(17f, 22f)
                moveTo(18f, 2f); lineTo(6f, 2f); lineTo(6f, 9f); curveTo(6f, 12.31f, 8.69f, 15f, 12f, 15f); curveTo(15.31f, 15f, 18f, 12.31f, 18f, 9f); close()
            }
        }
    }

    val AlertCircle: ImageVector by lazy {
        strokeIcon("AlertCircle") {
            strokePath {
                moveTo(22f, 12f); curveTo(22f, 17.52f, 17.52f, 22f, 12f, 22f); curveTo(6.48f, 22f, 2f, 17.52f, 2f, 12f); curveTo(2f, 6.48f, 6.48f, 2f, 12f, 2f); curveTo(17.52f, 2f, 22f, 6.48f, 22f, 12f); close()
                moveTo(12f, 8f); lineTo(12f, 12f)
                moveTo(12f, 16f); lineTo(12.01f, 16f)
            }
        }
    }

    val UserCheck: ImageVector by lazy {
        strokeIcon("UserCheck") {
            strokePath {
                moveTo(16f, 21f); lineTo(16f, 19f); curveTo(16f, 16.8f, 14.2f, 15f, 12f, 15f); lineTo(6f, 15f); curveTo(3.8f, 15f, 2f, 16.8f, 2f, 19f); lineTo(2f, 21f)
                moveTo(13f, 7f); curveTo(13f, 9.21f, 11.21f, 11f, 9f, 11f); curveTo(6.79f, 11f, 5f, 9.21f, 5f, 7f); curveTo(5f, 4.79f, 6.79f, 3f, 9f, 3f); curveTo(11.21f, 3f, 13f, 4.79f, 13f, 7f); close()
                moveTo(16f, 11f); lineTo(18f, 13f); lineTo(22f, 9f)
            }
        }
    }

    val WifiOff: ImageVector by lazy {
        strokeIcon("WifiOff") {
            strokePath {
                moveTo(2f, 2f); lineTo(22f, 22f)
                moveTo(8.5f, 16.5f); curveTo(10.43f, 14.57f, 13.57f, 14.57f, 15.5f, 16.5f)
                moveTo(5f, 12.86f); curveTo(6.48f, 11.38f, 8.27f, 10.46f, 10.17f, 10.13f)
                moveTo(16.72f, 11.06f); curveTo(17.57f, 11.55f, 18.35f, 12.16f, 19.06f, 12.88f)
                moveTo(2f, 8.82f); curveTo(3.67f, 7.2f, 5.65f, 6.01f, 7.82f, 5.34f)
                moveTo(13.86f, 5.06f); curveTo(16.91f, 5.48f, 19.77f, 6.8f, 22f, 8.82f)
                moveTo(12f, 20f); lineTo(12.01f, 20f)
            }
        }
    }
}
