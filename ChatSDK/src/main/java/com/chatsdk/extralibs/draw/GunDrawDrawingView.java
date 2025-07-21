package com.chatsdk.extralibs.draw;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

/**
 * This is demo code to accompany the Mobiletuts+ tutorial series: - Android
 * SDK: Create a Drawing App
 * 
 * Sue Smith August 2013
 * 
 */
public class GunDrawDrawingView extends View {

	// drawing path
	private Path drawPath;
	// drawing and canvas paint
	private Paint drawPaint, canvasPaint;
	// initial color
	private int paintColor = 0xFF000000;
	// canvas
	private Canvas drawCanvas;
	// canvas bitmap
	private Bitmap canvasBitmap;
	// brush sizes
	private float brushSize, lastBrushSize;
	// erase flag
	private boolean erase = false;

	private boolean isDrawAble = true;

	private int typePolygon = DrawInfo.TYPE_PEN;

	private List<DrawInfo> drawInfos = new ArrayList<DrawInfo>();
	private List<DrawInfo> drawInfoUndos = new ArrayList<DrawInfo>();

	public GunDrawDrawingView(Context context, AttributeSet attrs) {
		super(context, attrs);
		setupDrawing();
	}

	// setup drawing
	private void setupDrawing() {

		// prepare for drawing and setup paint stroke properties
		brushSize = 20;
		lastBrushSize = brushSize;
		drawPath = new Path();
		newPaint(paintColor, brushSize);
		canvasPaint = new Paint(Paint.DITHER_FLAG);
	}

	private void newPaint(int paintColor, float brushSize) {
		drawPaint = new Paint();
		drawPaint.setColor(paintColor);
		drawPaint.setAntiAlias(true);
		drawPaint.setStrokeWidth(brushSize);
		drawPaint.setStyle(Paint.Style.STROKE);
		drawPaint.setStrokeJoin(Paint.Join.ROUND);
		drawPaint.setStrokeCap(Paint.Cap.ROUND);
	}

	// size assigned to view
	@Override
	protected void onSizeChanged(int w, int h, int oldw, int oldh) {
		super.onSizeChanged(w, h, oldw, oldh);
		canvasBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_4444);
		drawCanvas = new Canvas(canvasBitmap);
	}

	// draw the view - will be called after touch event
	@Override
	protected void onDraw(Canvas canvas) {
		for (DrawInfo drawInfo : drawInfos) {
			switch (drawInfo.type) {
			case DrawInfo.TYPE_PEN: {
				canvas.drawPath(drawInfo.path, drawInfo.paint);
			}
				break;
			case DrawInfo.TYPE_LINE: {
				canvas.drawLine(drawInfo.start.x, drawInfo.start.y, drawInfo.end.x, drawInfo.end.y, drawInfo.paint);
			}
				break;
			case DrawInfo.TYPE_SQUARE: {
				float left = drawInfo.start.x;
				float top = drawInfo.start.y;
				float right = drawInfo.end.x;
				float bottom = drawInfo.end.y;
				if (left > right) {
					left = drawInfo.end.x;
					right = drawInfo.start.x;
				}
				if (top > bottom) {
					top = drawInfo.end.y;
					bottom = drawInfo.start.y;
				}
				canvas.drawRect(left, top, right, bottom, drawInfo.paint);
			}
				break;
			case DrawInfo.TYPE_CIRCLE: {
				canvas.drawCircle(drawInfo.getCenter().x, drawInfo.getCenter().y, drawInfo.getRadius(), drawInfo.paint);
			}
				break;
			default:
				break;
			}
		}
	}

	// register user touches as drawing action
	DrawInfo drawInfo;

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		float touchX = event.getX();
		float touchY = event.getY();
		// respond to down, move and up events

		if (isDrawAble) {
			switch (event.getAction()) {
			case MotionEvent.ACTION_DOWN: {
				drawInfoUndos.clear();
				drawPath.reset();
				drawPath.moveTo(touchX, touchY);

				drawInfo = new DrawInfo();
				drawInfo.path = drawPath;
				drawInfo.paint = drawPaint;
				drawInfo.type = typePolygon;
				drawInfo.start = new GPoint(touchX, touchY);
				drawInfo.end = new GPoint(touchX, touchY);
				drawInfos.add(drawInfo);
				invalidate();
			}
				break;
			case MotionEvent.ACTION_MOVE: {
				// drawPath.lineTo(touchX, touchY);
				drawInfo.path.lineTo(touchX, touchY);
				drawInfo.end = new GPoint(touchX, touchY);
				invalidate();
			}
				break;
			case MotionEvent.ACTION_UP: {
				// drawPath.lineTo(touchX, touchY);
				// drawCanvas.drawPath(drawPath, drawPaint);
				drawPath = new Path();
				newPaint(paintColor, brushSize);

				drawInfo.path.lineTo(touchX, touchY);
				drawInfo.end = new GPoint(touchX, touchY);
				invalidate();
			}
				break;
			default:
				return false;
			}
		}
		// redraw
		invalidate();
		return true;

	}

	public boolean onClickUndo() {
		if (drawInfos.size() > 0) {
			drawInfoUndos.add(drawInfos.remove(drawInfos.size() - 1));
			invalidate();
		} else {
		}
		return true;
	}

	public void onClickRedo() {
		if (drawInfoUndos.size() > 0) {
			drawInfos.add(drawInfoUndos.remove(drawInfoUndos.size() - 1));
			invalidate();
		} else {
		}
	}

	public int getTypePolygon() {
		return typePolygon;
	}

	public void setTypePolygon(int typePolygon) {
		this.typePolygon = typePolygon;
	}

	// update color
	public void setColor(String newColor) {
		invalidate();
		paintColor = Color.parseColor(newColor);
		drawPaint.setColor(paintColor);
	}

	// set brush size
	public void setBrushSize(float newSize) {
		float pixelAmount = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, newSize, getResources()
				.getDisplayMetrics());
		brushSize = pixelAmount;
		drawPaint.setStrokeWidth(brushSize);
	}

	// get and set last brush size
	public void setLastBrushSize(float lastSize) {
		lastBrushSize = lastSize;
	}

	public float getLastBrushSize() {
		return lastBrushSize;
	}

	// set erase true or false
	public void setErase(boolean isErase) {
		erase = isErase;
		if (erase) {
			drawPaint.setColor(Color.WHITE);
		} else {
			drawPaint.setColor(paintColor);
		}
	}

	// start new drawing
	public void startNew() {
		drawCanvas.drawColor(0, PorterDuff.Mode.CLEAR);
		invalidate();
	}

	public void setDrawAble(boolean isDrawAble) {
		this.isDrawAble = isDrawAble;
	}

	class DrawInfo {
		public Path path;
		public Paint paint;
		public int type;
		public GPoint start, end;
		public Circle circle;
		public Rect rect;

		public static final int TYPE_PEN = 0;
		public static final int TYPE_LINE = 1;
		public static final int TYPE_SQUARE = 2;
		public static final int TYPE_CIRCLE = 3;

		public GPoint getCenter() {
			return new GPoint((start.x + end.x) / 2, (start.y + end.y) / 2);
		}

		public float getRadius() {
			return (float) (Math.sqrt((start.x - end.x) * (start.x - end.x) + (start.y - end.y) * (start.y - end.y)) / 2);
		}
	}

	public class GPoint {
		public float x, y;

		public GPoint(float x, float y) {
			this.x = x;
			this.y = y;
		}
	}

	public class Line {
		public float startX, startY, endX, endY;
	}

	public class Circle {
		public float centerX, centerY, radius;

		public void setCenter(Point start, Point end) {
			centerX = (start.x + end.x) / 2;
			centerY = (start.y + end.y) / 2;
		}
	}
}
