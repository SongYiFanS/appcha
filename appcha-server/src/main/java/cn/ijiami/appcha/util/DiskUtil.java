package cn.ijiami.appcha.util;

import cn.ijiami.appcha.entity.Disk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

public class DiskUtil {
    private static final Logger LOG = LoggerFactory.getLogger(DiskUtil.class);

        public DiskUtil() {
        }

        public static Disk getDiskUsage() {
            Disk disk = new Disk();

            try {
                Runtime rt = Runtime.getRuntime();
                Process p = rt.exec("df -hl");
                BufferedReader in = null;

                try {
                    in = new BufferedReader(new InputStreamReader(p.getInputStream()));
                    String str = null;
                    String[] strArray = null;
                    int line = 0;

                    while(true) {
                        do {
                            if ((str = in.readLine()) == null) {
                                return disk;
                            }

                            ++line;
                        } while(line != 2);

                        int m = 0;
                        strArray = str.split(" ");
                        String[] var8 = strArray;
                        int var9 = strArray.length;

                        for(int var10 = 0; var10 < var9; ++var10) {
                            String para = var8[var10];
                            if (para.trim().length() != 0) {
                                ++m;
                                double size = 0.0D;
                                if (!para.endsWith("G") && !para.endsWith("Gi")) {
                                    if (para.endsWith("T")) {
                                        size = Double.parseDouble(para.substring(0, para.indexOf("T"))) * 1000.0D * 1000.0D;
                                    } else if (para.endsWith("M")) {
                                        size = Double.parseDouble(para.substring(0, para.indexOf("M")));
                                    }
                                } else {
                                    size = Double.parseDouble(para.substring(0, para.indexOf("G"))) * 1000.0D;
                                }

                                if (m == 2) {
                                    disk.setTotal(size);
                                }

                                if (m == 3) {
                                    disk.setUsed(size);
                                }

                                if (m == 4) {
                                    disk.setAvailableUse(size);
                                }
                            }
                        }
                    }
                } catch (Exception var18) {
                    LOG.error(var18.getMessage());
                } finally {
                    in.close();
                }
            } catch (Exception var20) {
                LOG.error(var20.getMessage());
            }

            return disk;
        }

        public static Disk getDiskInfo(String path) {
            Disk disk = new Disk();
            File file = new File(path);
            if (!file.exists()) {
                file.mkdirs();
            }

            disk.setTotal((double)file.getTotalSpace() / 1048576.0D);
            disk.setAvailableUse((double)file.getUsableSpace() / 1048576.0D);
            disk.setUsed((double)(file.getTotalSpace() - file.getUsableSpace()) / 1048576.0D);
            return disk;
        }

        public static boolean isDiskAvailable(long size, int diskHoldSize, String path) {
            Disk disk = getDiskInfo(path);
            double availableTotalUse = disk.getAvailableUse() * 1024.0D * 1024.0D - (double)((long)(diskHoldSize * 1024) * 1024L);
            LOG.info("size:" + size + " disk.getAvailableUse():" + disk.getAvailableUse() + "  availableTotalUse:" + availableTotalUse + "  diskHoldSize:" + diskHoldSize);
            return (double)size <= availableTotalUse;
        }
}
