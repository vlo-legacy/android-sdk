package com.chatsdk.extralibs.draw;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.view.ViewGroup;
import android.widget.FrameLayout.LayoutParams;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.SeekBar.OnSeekBarChangeListener;

import com.chatsdk.R;
import com.chatsdk.activity.GunDrawActivity;
import com.chatsdk.common.Common;
import com.chatsdk.extralibs.draw.GunDrawDrawingView.DrawInfo;

public class GunDrawFragment extends Fragment implements GunDrawOnColorSelect {
	private static float BRUSH_SIZE_DEFAULT = 10.0f;
	private ImageButton btnBrush, btnColor, btnPen, btnEraser;
	private ImageView imvBrushSizeSelected;
	private SeekBar sbBrushSize;
	private GridView gvColor;
	private Context mContext;
	private View vBrushDetail;
	private String colorSelected = colorToString(Color.BLACK);
	private float brushSize = BRUSH_SIZE_DEFAULT;
	private int actionSelect;// draw or eraser

	private View btnPolygonPen, btnPolygonLine, btnPolygonSquare, btnPolygonCircle;
	private ImageView imPolygonPen, imPolygonLine, imPolygonSquare, imPolygonCircle;

	private GunDrawActivity drawActivity;

	// custom drawing view
	private GunDrawDrawingView drawView;

	@Override
	public void onCreate(Bundle saveBundle) {
		super.onCreate(saveBundle);
		mContext = getActivity();
	}

	@Override
	public void onAttach(Activity activity) {
		super.onAttach(activity);
		drawActivity = (GunDrawActivity) activity;
	}

	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle saveBundle) {
		View view = inflater.inflate(R.layout.azstack_gun_draw_fragment, null);

		setContentView(view);
		setListener();

		colorSelect(0xff000000);

		return view;
	}

	private void setContentView(View view) {
		btnBrush = (ImageButton) view.findViewById(R.id.v_brush);
		btnColor = (ImageButton) view.findViewById(R.id.v_color);
		btnPen = (ImageButton) view.findViewById(R.id.v_pen);
		btnEraser = (ImageButton) view.findViewById(R.id.v_eraser);
		sbBrushSize = (SeekBar) view.findViewById(R.id.sb_brush_size);
		gvColor = (GridView) view.findViewById(R.id.gv_color);
		vBrushDetail = view.findViewById(R.id.v_brush_detail);
		imvBrushSizeSelected = (ImageView) view.findViewById(R.id.imv_brush_size_selected);
		btnPolygonPen = view.findViewById(R.id.btn_polygon_pen);
		btnPolygonLine = view.findViewById(R.id.btn_polygon_line);
		btnPolygonSquare = view.findViewById(R.id.btn_polygon_square);
		btnPolygonCircle = view.findViewById(R.id.btn_polygon_circle);
		imPolygonPen = (ImageView) view.findViewById(R.id.im_polygon_pen);
		imPolygonLine = (ImageView) view.findViewById(R.id.im_polygon_line);
		imPolygonSquare = (ImageView) view.findViewById(R.id.im_polygon_square);
		imPolygonCircle = (ImageView) view.findViewById(R.id.im_polygon_circle);

		// get drawing view
		drawView = (GunDrawDrawingView) view.findViewById(R.id.drawing);

		setBrushSize(BRUSH_SIZE_DEFAULT);

		int columnWidth = Common.screenSize.x / 9;
		gvColor.setColumnWidth(columnWidth);

		setGridColor();
	}

	private void setListener() {
		btnPolygonPen.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				drawView.setTypePolygon(DrawInfo.TYPE_PEN);

				toolSelected(R.id.v_pen);
				vBrushDetail.setVisibility(View.GONE);
				gvColor.setVisibility(View.GONE);
				drawView.setDrawAble(true);

				penClicked();

				imPolygonPen.setImageResource(R.drawable.azstack_polygon_pen_s);
				imPolygonLine.setImageResource(R.drawable.azstack_polygon_line);
				imPolygonSquare.setImageResource(R.drawable.azstack_polygon_square);
				imPolygonCircle.setImageResource(R.drawable.azstack_polygon_circle);
			}
		});
		btnPolygonLine.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				drawView.setTypePolygon(DrawInfo.TYPE_LINE);

				toolSelected(R.id.v_pen);
				vBrushDetail.setVisibility(View.GONE);
				gvColor.setVisibility(View.GONE);
				drawView.setDrawAble(true);

				penClicked();

				imPolygonPen.setImageResource(R.drawable.azstack_polygon_pen);
				imPolygonLine.setImageResource(R.drawable.azstack_polygon_line_s);
				imPolygonSquare.setImageResource(R.drawable.azstack_polygon_square);
				imPolygonCircle.setImageResource(R.drawable.azstack_polygon_circle);
			}
		});
		btnPolygonSquare.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				drawView.setTypePolygon(DrawInfo.TYPE_SQUARE);

				toolSelected(R.id.v_pen);
				vBrushDetail.setVisibility(View.GONE);
				gvColor.setVisibility(View.GONE);
				drawView.setDrawAble(true);

				penClicked();

				imPolygonPen.setImageResource(R.drawable.azstack_polygon_pen);
				imPolygonLine.setImageResource(R.drawable.azstack_polygon_line);
				imPolygonSquare.setImageResource(R.drawable.azstack_polygon_square_s);
				imPolygonCircle.setImageResource(R.drawable.azstack_polygon_circle);
			}
		});
		btnPolygonCircle.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				drawView.setTypePolygon(DrawInfo.TYPE_CIRCLE);

				toolSelected(R.id.v_pen);
				vBrushDetail.setVisibility(View.GONE);
				gvColor.setVisibility(View.GONE);
				drawView.setDrawAble(true);

				penClicked();

				imPolygonPen.setImageResource(R.drawable.azstack_polygon_pen);
				imPolygonLine.setImageResource(R.drawable.azstack_polygon_line);
				imPolygonSquare.setImageResource(R.drawable.azstack_polygon_square);
				imPolygonCircle.setImageResource(R.drawable.azstack_polygon_circle_s);
			}
		});
		btnBrush.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View arg0) {
				toolSelected(R.id.v_brush);
				vBrushDetail.setVisibility(View.VISIBLE);
				gvColor.setVisibility(View.GONE);
				drawView.setDrawAble(false);
			}
		});

		btnColor.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View arg0) {
				toolSelected(R.id.v_color);
				vBrushDetail.setVisibility(View.GONE);
				gvColor.setVisibility(View.VISIBLE);
				drawView.setDrawAble(false);
			}
		});

		btnPen.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View arg0) {
				toolSelected(R.id.v_pen);
				vBrushDetail.setVisibility(View.GONE);
				gvColor.setVisibility(View.GONE);
				drawView.setDrawAble(true);

				penClicked();
			}
		});

		btnEraser.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View arg0) {
				toolSelected(R.id.v_eraser);
				vBrushDetail.setVisibility(View.GONE);
				gvColor.setVisibility(View.GONE);
				drawView.setDrawAble(true);

				eraserClicked();
			}
		});

		sbBrushSize.setOnSeekBarChangeListener(new OnSeekBarChangeListener() {

			@Override
			public void onStopTrackingTouch(SeekBar seekBar) {
			}

			@Override
			public void onStartTrackingTouch(SeekBar seekBar) {
			}

			@Override
			public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
				setBrushSize(30 * (float) seekBar.getProgress() / (float) seekBar.getMax());
			}
		});
		drawView.setOnTouchListener(new OnTouchListener() {

			@Override
			public boolean onTouch(View arg0, MotionEvent arg1) {
				if (actionSelect == 0) {
					toolSelected(R.id.v_pen);
					vBrushDetail.setVisibility(View.GONE);
					gvColor.setVisibility(View.GONE);
					drawView.setDrawAble(true);

					penClicked();
				} else if (actionSelect == 1) {
					toolSelected(R.id.v_eraser);
					vBrushDetail.setVisibility(View.GONE);
					gvColor.setVisibility(View.GONE);
					drawView.setDrawAble(true);

					eraserClicked();
				}
				return false;
			}
		});
	}

	public void undo() {
		drawActivity.showButtonSend(drawView.onClickUndo());
	}

	public void redo() {
		drawView.onClickRedo();
	}

	public void clear() {

	}

	// user clicked pen
	public void penClicked() {
		drawView.setErase(false);
		drawView.setColor(colorSelected);
		drawView.setBrushSize(brushSize);
		drawView.setLastBrushSize(brushSize);
	}

	// user clicked eraser
	public void eraserClicked() {
		drawView.setErase(true);
		drawView.setBrushSize(brushSize);
		drawView.setLastBrushSize(brushSize);
	}

	private void setGridColor() {
		int color = 0xff000000;
		if (colorSelected.equals("#000000")) {
			color = 0xff000000;
		} else {
			color = Integer.valueOf(colorSelected);
		}
		GunDrawGirdViewColorAdapter mAdapter = new GunDrawGirdViewColorAdapter(mContext, this, color);
		gvColor.setAdapter(mAdapter);
	}

	private void toolSelected(int rid) {
		if (rid == R.id.v_brush) {
			btnBrush.setImageResource(R.drawable.azstack_ng_dr_btn_brush_s);
			btnColor.setImageResource(R.drawable.azstack_ng_dr_btn_color_n);
			btnPen.setImageResource(R.drawable.azstack_ng_dr_btn_pen_n);
			btnEraser.setImageResource(R.drawable.azstack_ng_dr_btn_eraser_n);
			// btnBrush.setBackgroundResource(R.color.app_color);
			// btnColor.setBackgroundResource(R.color.home_background);
			// btnPen.setBackgroundResource(R.color.home_background);
			// btnEraser.setBackgroundResource(R.color.home_background);
		} else if (rid == R.id.v_color) {
			btnBrush.setImageResource(R.drawable.azstack_ng_dr_btn_brush_n);
			btnColor.setImageResource(R.drawable.azstack_ng_dr_btn_color_s);
			btnPen.setImageResource(R.drawable.azstack_ng_dr_btn_pen_n);
			btnEraser.setImageResource(R.drawable.azstack_ng_dr_btn_eraser_n);
			// btnBrush.setBackgroundResource(R.color.home_background);
			// btnColor.setBackgroundResource(R.color.app_color);
			// btnPen.setBackgroundResource(R.color.home_background);
			// btnEraser.setBackgroundResource(R.color.home_background);
		} else if (rid == R.id.v_pen) {
			btnBrush.setImageResource(R.drawable.azstack_ng_dr_btn_brush_n);
			btnColor.setImageResource(R.drawable.azstack_ng_dr_btn_color_n);
			btnPen.setImageResource(R.drawable.azstack_ng_dr_btn_pen_s);
			btnEraser.setImageResource(R.drawable.azstack_ng_dr_btn_eraser_n);
			// btnBrush.setBackgroundResource(R.color.home_background);
			// btnColor.setBackgroundResource(R.color.home_background);
			// btnPen.setBackgroundResource(R.color.app_color);
			// btnEraser.setBackgroundResource(R.color.home_background);
			actionSelect = 0;
		} else if (rid == R.id.v_eraser) {
			btnBrush.setImageResource(R.drawable.azstack_ng_dr_btn_brush_n);
			btnColor.setImageResource(R.drawable.azstack_ng_dr_btn_color_n);
			btnPen.setImageResource(R.drawable.azstack_ng_dr_btn_pen_n);
			btnEraser.setImageResource(R.drawable.azstack_ng_dr_btn_eraser_s);
			// btnBrush.setBackgroundResource(R.color.home_background);
			// btnColor.setBackgroundResource(R.color.home_background);
			// btnPen.setBackgroundResource(R.color.home_background);
			// btnEraser.setBackgroundResource(R.color.app_color);
			actionSelect = 1;
		}
	}

	@Override
	public void colorSelect(int color) {
		colorSelected = colorToString(color);
		drawActivity.colorSelect(color);
	}

	private void setBrushSize(float size) {
		brushSize = size;

		float pixelAmount = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, size, getResources()
				.getDisplayMetrics());

		LayoutParams pr = (LayoutParams) imvBrushSizeSelected.getLayoutParams();
		pr.width = (int) pixelAmount;
		pr.height = (int) pixelAmount;
		imvBrushSizeSelected.setLayoutParams(pr);
	}

	private String colorToString(int color) {
		return String.format("#%06X", 0xffffff & color);
	}

	public String saveImage() {
		try {
			drawView.setDrawingCacheEnabled(true);
			Bitmap bm = Bitmap.createBitmap(drawView.getDrawingCache());
			drawView.setDrawingCacheEnabled(false);
			// save
			GunDrawBitmapUtils.saveBitmap(mContext, bm);
			return GunDrawSessionCommon.file.getPath();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
}
