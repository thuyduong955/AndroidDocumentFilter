package com.namangarg.androiddocumentfilter;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.opencv.android.OpenCVLoader;
import org.opencv.android.Utils;
import org.opencv.core.Core;
import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.imgproc.Imgproc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ShadowRemovalFilter {
    private static final String TAG = "ShadowRemovalFilter";

    static {
        if (!OpenCVLoader.initDebug()) {
            Log.d(TAG, "OpenCV initDebug failed, trying System.loadLibrary...");
            try {
                System.loadLibrary("opencv_java");
                Log.d(TAG, "OpenCV native library loaded successfully.");
            } catch (UnsatisfiedLinkError e) {
                Log.e(TAG, "Could not load native library!", e);
            }
        }
    }

    private final Executor executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    public void getShadowFilteredImage(Bitmap bitmap, final MyCallBack<Bitmap> callBack) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Mat srcMat = new Mat();
                    Utils.bitmapToMat(bitmap, srcMat);

                    // Chuyển sang HSV
                    Mat bgrMat = new Mat();
                    Imgproc.cvtColor(srcMat, bgrMat, Imgproc.COLOR_RGBA2BGR);
                    Mat hsvMat = new Mat();
                    Imgproc.cvtColor(bgrMat, hsvMat, Imgproc.COLOR_BGR2HSV);

                    // Tách kênh V
                    List<Mat> channels = new ArrayList<>(3);
                    Core.split(hsvMat, channels);
                    Mat vChannel = channels.get(2);

                    // Giãn nở ảnh (Dilate) với kernel 7x7
                    Mat dilatedMat = new Mat();
                    Mat kernel = Mat.ones(7, 7, CvType.CV_32F);
                    Imgproc.dilate(vChannel, dilatedMat, kernel);

                    // Làm mịn ảnh (Median Blur) với ksize = 21
                    Mat blurredMat = new Mat();
                    Imgproc.medianBlur(dilatedMat, blurredMat, 21);

                    // Tính AbsDiff giữa ảnh gốc và ảnh đã làm mịn
                    Mat diffMat = new Mat();
                    Core.absdiff(vChannel, blurredMat, diffMat);

                    // Đảo ngược (Bitwise Not)
                    Mat invertedMat = new Mat();
                    Core.bitwise_not(diffMat, invertedMat);

                    // Chuẩn hóa (Normalize)
                    Mat normalizedV = new Mat();
                    Core.normalize(invertedMat, normalizedV, 0, 255, Core.NORM_MINMAX, CvType.CV_8UC1);

                    // Gộp lại các kênh
                    channels.set(2, normalizedV);
                    Mat resultHsvMat = new Mat();
                    Core.merge(channels, resultHsvMat);

                    // Chuyển về RGBA để hiển thị Bitmap
                    Mat resultBgrMat = new Mat();
                    Imgproc.cvtColor(resultHsvMat, resultBgrMat, Imgproc.COLOR_HSV2BGR);
                    Mat resultRgbaMat = new Mat();
                    Imgproc.cvtColor(resultBgrMat, resultRgbaMat, Imgproc.COLOR_BGR2RGBA);

                    final Bitmap resultBitmap = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);
                    Utils.matToBitmap(resultRgbaMat, resultBitmap);

                    // Cleanup
                    srcMat.release(); bgrMat.release(); hsvMat.release();
                    dilatedMat.release(); blurredMat.release(); diffMat.release();
                    invertedMat.release(); normalizedV.release(); resultHsvMat.release();
                    resultBgrMat.release(); resultRgbaMat.release(); kernel.release();
                    for (Mat m : channels) m.release();

                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            callBack.onComplete(resultBitmap);
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "Error processing image", e);
                }
            }
        });
    }
}
