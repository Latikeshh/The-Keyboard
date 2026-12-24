package com.laki.keyboard.utils.bubble.svg;

import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.core.graphics.PathParser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Auto-generated from res/drawable SVG assets.
 * Use getCase(caseIndex) or drawCase(...) for manual canvas drawing.
 */
public final class SvgPathCaseLibrary {

    private SvgPathCaseLibrary() {
    }

    @NonNull
    public static SvgCase getCase(int caseIndex) {
        return SvgCaseRegistry.getCase(caseIndex);
    }

    @NonNull
    public static SvgCase getNumberCase(int digit) {
        return SvgCaseRegistry.getNumberCase(digit);
    }

    public static void drawCase(@NonNull Canvas canvas, @NonNull RectF bounds, int caseIndex, @NonNull Paint basePaint) {
        SvgCase svgCase = getCase(caseIndex);
        if (svgCase.layers.isEmpty() || svgCase.viewportWidth <= 0f || svgCase.viewportHeight <= 0f) {
            return;
        }

        float scale = Math.min(bounds.width() / svgCase.viewportWidth, bounds.height() / svgCase.viewportHeight);
        float dx = bounds.left + (bounds.width() - (svgCase.viewportWidth * scale)) * 0.5f;
        float dy = bounds.top + (bounds.height() - (svgCase.viewportHeight * scale)) * 0.5f;

        Paint paint = new Paint(basePaint);
        paint.setStyle(Paint.Style.FILL);

        canvas.save();
        canvas.translate(dx, dy);
        canvas.scale(scale, scale);

        for (Layer layer : svgCase.layers) {
            Path path = PathParser.createPathFromPathData(layer.pathData);
            if (path == null) {
                continue;
            }
            paint.setColor(layer.fillColor);
            canvas.drawPath(path, paint);
        }

        canvas.restore();
    }

    @NonNull
    public static Path getAlphabetPathForLetter(char letter) {
        int caseIndex = toCaseIndex(letter);
        if (caseIndex < 0) {
            return new Path();
        }
        return getAlphabetPathForCase(caseIndex);
    }

    @NonNull
    public static Path getNumberPathForDigit(char digit) {
        if (digit < '0' || digit > '9') {
            return new Path();
        }
        return getNumberPathForDigit(digit - '0');
    }

    @NonNull
    public static Path getNumberPathForDigit(int digit) {
        SvgCase svgCase = getNumberCase(digit);
        if (svgCase.layers.isEmpty()) {
            return new Path();
        }

        Path basePath = null;
        int baseLayerIndex = -1;
        for (int i = 0; i < svgCase.layers.size(); i++) {
            Path candidate = buildLayerPath(svgCase.layers.get(i), svgCase.viewportWidth, svgCase.viewportHeight);
            if (candidate == null) {
                continue;
            }

            if (isLikelyViewportFrame(candidate, svgCase.viewportWidth, svgCase.viewportHeight)) {
                continue;
            }

            RectF candidateBounds = new RectF();
            candidate.computeBounds(candidateBounds, true);
            if (candidateBounds.width() <= 0f || candidateBounds.height() <= 0f) {
                continue;
            }

            basePath = candidate;
            baseLayerIndex = i;
            break;
        }

        if (basePath == null) {
            return new Path();
        }

        RectF baseBounds = new RectF();
        basePath.computeBounds(baseBounds, true);
        for (int i = 0; i < svgCase.layers.size(); i++) {
            if (i == baseLayerIndex) {
                continue;
            }
            Path extra = buildLayerPath(svgCase.layers.get(i), svgCase.viewportWidth, svgCase.viewportHeight);
            if (extra == null) {
                continue;
            }
            if (isLikelyViewportFrame(extra, svgCase.viewportWidth, svgCase.viewportHeight)) {
                continue;
            }
            if (isLikelyInnerHole(extra, baseBounds)) {
                basePath.addPath(extra);
            }
        }

        basePath.setFillType(Path.FillType.EVEN_ODD);
        return normalizeToSquare(basePath);
    }

    @NonNull
    public static Path getAlphabetPathForCase(int caseIndex) {
        SvgCase svgCase = getCase(caseIndex);
        if (svgCase.layers.isEmpty()) {
            return new Path();
        }

        Layer baseLayer = svgCase.layers.get(0);
        Path glyphPath = buildLayerPath(baseLayer, svgCase.viewportWidth, svgCase.viewportHeight);
        if (glyphPath == null) {
            return new Path();
        }

        RectF baseBounds = new RectF();
        glyphPath.computeBounds(baseBounds, true);
        if (baseBounds.width() <= 0f || baseBounds.height() <= 0f) {
            return new Path();
        }

        for (int i = 1; i < svgCase.layers.size(); i++) {
            Layer layer = svgCase.layers.get(i);
            Path extraPath = buildLayerPath(layer, svgCase.viewportWidth, svgCase.viewportHeight);
            if (extraPath == null) {
                continue;
            }
            if (isLikelyInnerHole(extraPath, baseBounds)) {
                glyphPath.addPath(extraPath);
            }
        }

        glyphPath.setFillType(Path.FillType.EVEN_ODD);

        return normalizeToSquare(glyphPath);
    }

    public static void drawDigit(@NonNull Canvas canvas, @NonNull RectF bounds, int digit, @NonNull Paint paint) {
        Path path = getNumberPathForDigit(digit);
        RectF pb = new RectF();
        path.computeBounds(pb, true);
        if (pb.width() <= 0f || pb.height() <= 0f) {
            return;
        }

        float scale = Math.min(bounds.width() / pb.width(), bounds.height() / pb.height());
        float dx = bounds.left + (bounds.width() - pb.width() * scale) * 0.5f;
        float dy = bounds.top + (bounds.height() - pb.height() * scale) * 0.5f;

        canvas.save();
        canvas.translate(dx, dy);
        canvas.scale(scale, scale);
        canvas.translate(-pb.left, -pb.top);
        canvas.drawPath(path, paint);
        canvas.restore();
    }

    private static int toCaseIndex(char letter) {
        char upper = Character.toUpperCase(letter);
        for (int i = 0; i < 26; i++) {
            if (upper == (char) ('A' + i)) {
                return i;
            }
        }
        return -1;
    }

    @NonNull
    private static String stripOuterFrameContour(@NonNull String pathData, float viewportWidth, float viewportHeight) {
        int secondMoveIndex = findSecondMoveIndex(pathData);
        if (secondMoveIndex < 0) {
            return pathData;
        }

        String firstContour = pathData.substring(0, secondMoveIndex).trim();
        Path firstPath = PathParser.createPathFromPathData(firstContour);
        if (firstPath == null) {
            return pathData;
        }

        RectF firstBounds = new RectF();
        firstPath.computeBounds(firstBounds, true);
        boolean spansViewport =
                firstBounds.width() >= viewportWidth * 0.95f
                        && firstBounds.height() >= viewportHeight * 0.95f;
        if (!spansViewport) {
            return pathData;
        }

        String stripped = pathData.substring(secondMoveIndex).trim();
        return stripped.isEmpty() ? pathData : stripped;
    }

    private static int findSecondMoveIndex(@NonNull String pathData) {
        int moveCount = 0;
        for (int i = 0; i < pathData.length(); i++) {
            char c = pathData.charAt(i);
            if (c == 'M' || c == 'm') {
                moveCount++;
                if (moveCount == 2) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static Path buildLayerPath(@NonNull Layer layer, float viewportWidth, float viewportHeight) {
        String stripped = stripOuterFrameContour(layer.pathData, viewportWidth, viewportHeight);
        Path path = PathParser.createPathFromPathData(stripped);
        if (path == null) {
            return null;
        }

        if (layer.translateX != 0f || layer.translateY != 0f) {
            Matrix matrix = new Matrix();
            matrix.postTranslate(layer.translateX, layer.translateY);
            path.transform(matrix);
        }
        return path;
    }

    private static boolean isLikelyInnerHole(@NonNull Path candidate, @NonNull RectF baseBounds) {
        RectF candidateBounds = new RectF();
        candidate.computeBounds(candidateBounds, true);
        if (candidateBounds.width() <= 0f || candidateBounds.height() <= 0f) {
            return false;
        }

        float baseArea = baseBounds.width() * baseBounds.height();
        float candidateArea = candidateBounds.width() * candidateBounds.height();
        if (baseArea <= 0f || candidateArea <= 0f) {
            return false;
        }

        float minInsetX = Math.max(1f, baseBounds.width() * 0.02f);
        float minInsetY = Math.max(1f, baseBounds.height() * 0.02f);

        boolean reasonablySized =
                candidateArea < (baseArea * 0.42f) && candidateArea > (baseArea * 0.01f);
        boolean insideBase = candidateBounds.left >= (baseBounds.left + minInsetX)
                && candidateBounds.top >= (baseBounds.top + minInsetY)
                && candidateBounds.right <= (baseBounds.right - minInsetX)
                && candidateBounds.bottom <= (baseBounds.bottom - minInsetY);
        return reasonablySized && insideBase;
    }

    private static boolean isLikelyViewportFrame(@NonNull Path candidate, float viewportWidth, float viewportHeight) {
        if (viewportWidth <= 0f || viewportHeight <= 0f) {
            return false;
        }

        RectF b = new RectF();
        candidate.computeBounds(b, true);
        if (b.width() <= 0f || b.height() <= 0f) {
            return false;
        }

        return b.width() >= (viewportWidth * 0.95f)
                && b.height() >= (viewportHeight * 0.95f);
    }

    @NonNull
    private static Path normalizeToSquare(@NonNull Path source) {
        RectF b = new RectF();
        source.computeBounds(b, true);
        if (b.width() <= 0f || b.height() <= 0f) {
            return new Path();
        }

        final float side = 1000f;
        final float padding = 0.90f;
        float scale = (side * padding) / Math.max(b.width(), b.height());
        float scaledW = b.width() * scale;
        float scaledH = b.height() * scale;
        float dx = (side - scaledW) * 0.5f;
        float dy = (side - scaledH) * 0.5f;

        Matrix matrix = new Matrix();
        matrix.postTranslate(-b.left, -b.top);
        matrix.postScale(scale, scale);
        matrix.postTranslate(dx, dy);

        Path out = new Path();
        source.transform(matrix, out);
        return out;
    }

    @NonNull
    private static SvgCase emptyCase() {
        return new SvgCase(1f, 1f, Collections.<Layer>emptyList());
    }

    @NonNull
    public static List<Layer> layers(Layer... values) {
        List<Layer> list = new ArrayList<>(values.length);
        Collections.addAll(list, values);
        return list;
    }

    @NonNull
    public static Layer layer(@ColorInt int fillColor, @NonNull String pathData) {
        return new Layer(fillColor, pathData);
    }

    @NonNull
    public static Layer layer(@ColorInt int fillColor, @NonNull String pathData, float translateX, float translateY) {
        return new Layer(fillColor, pathData, translateX, translateY);
    }
}
