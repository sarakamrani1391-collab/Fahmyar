package com.example.domain.model

import kotlinx.serialization.Serializable

/**
 * انواع نمودارها و شکل‌های آموزشی ریاضی پایه نهم (پوشش ۸ فصل کتاب)
 * کاملاً مستقل از لایه اندروید و آماده رسم بومی در Jetpack Compose Canvas.
 */
@Serializable
enum class MathDiagramType {
  VENN_DIAGRAM,
  NUMBER_LINE,
  GEOMETRIC_TRIANGLES,
  COORDINATE_LINE_GRAPH,
  SOLID_3D_FIGURE,
  ALGEBRA_AREA_MODEL,
}

@Serializable
enum class VennHighlightRegion {
  NONE,
  UNION,
  INTERSECTION,
  ONLY_FIRST,
  ONLY_SECOND,
  COMPLEMENT,
}

@Serializable
data class VennDiagramSpec(
  val universalSetLabel: String = "U",
  val firstSetLabel: String = "A",
  val secondSetLabel: String = "B",
  val onlyFirstItems: List<String> = emptyList(),
  val intersectionItems: List<String> = emptyList(),
  val onlySecondItems: List<String> = emptyList(),
  val outsideItems: List<String> = emptyList(),
  val highlightedRegion: VennHighlightRegion = VennHighlightRegion.NONE,
)

@Serializable
data class NumberLinePoint(
  val value: Double,
  val label: String,
  val isIrrational: Boolean = false,
  val isHollow: Boolean = false,
)

@Serializable
data class NumberLineInterval(
  val startValue: Double,
  val endValue: Double,
  val startInclusive: Boolean = true,
  val endInclusive: Boolean = true,
  val label: String = "",
)

@Serializable
data class NumberLineSpec(
  val minValue: Int = -5,
  val maxValue: Int = 5,
  val points: List<NumberLinePoint> = emptyList(),
  val intervals: List<NumberLineInterval> = emptyList(),
  val showOrigin: Boolean = true,
)

@Serializable
data class GeometryTriangleSpec(
  val name: String,
  val sideLabels: List<String> = emptyList(),
  val angleLabels: List<String> = emptyList(),
  val equalSideTickCounts: List<Int> = emptyList(),
  val equalAngleArcCounts: List<Int> = emptyList(),
)

@Serializable
data class GeometryTrianglesSpec(
  val shapeKind: String = "TRIANGLE_PAIR",
  val firstTriangle: GeometryTriangleSpec,
  val secondTriangle: GeometryTriangleSpec? = null,
  val relationLabel: String = "",
  val highlightRule: String = "",
)

@Serializable
data class CoordinateLineSpec(
  val label: String,
  val slope: Double? = null,
  val yIntercept: Double? = null,
  val verticalX: Double? = null,
  val colorRole: String = "PRIMARY",
)

@Serializable
data class CoordinatePointSpec(
  val x: Double,
  val y: Double,
  val label: String,
)

@Serializable
data class CoordinateGraphSpec(
  val xMin: Int = -6,
  val xMax: Int = 6,
  val yMin: Int = -6,
  val yMax: Int = 6,
  val lines: List<CoordinateLineSpec> = emptyList(),
  val points: List<CoordinatePointSpec> = emptyList(),
)

@Serializable
enum class Solid3dKind {
  SPHERE,
  HEMISPHERE,
  CONE,
  PYRAMID,
  CYLINDER,
  PRISM,
  COMPOSITE,
}

@Serializable
data class Solid3dFigureSpec(
  val kind: Solid3dKind,
  val radiusLabel: String? = null,
  val heightLabel: String? = null,
  val slantOrEdgeLabel: String? = null,
  val baseDescription: String = "",
  val formulaHint: String = "",
)

@Serializable
data class AlgebraAreaSpec(
  val expressionTitle: String,
  val rowParts: List<String>,
  val colParts: List<String>,
  val cellProducts: List<String>,
  val summaryFormula: String = "",
)

@Serializable
data class MathVisualDiagram(
  val id: String,
  val type: MathDiagramType,
  val title: String,
  val caption: String = "",
  val vennSpec: VennDiagramSpec? = null,
  val numberLineSpec: NumberLineSpec? = null,
  val geometrySpec: GeometryTrianglesSpec? = null,
  val coordinateSpec: CoordinateGraphSpec? = null,
  val solid3dSpec: Solid3dFigureSpec? = null,
  val algebraAreaSpec: AlgebraAreaSpec? = null,
)
