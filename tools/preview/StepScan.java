import com.windykindy49.dreamrift.plane.PlaneField;

/** How the streams of a plane with relief step: StepScan salt x0 z0 size. Counts neighbouring stream columns by the height between them, and what a walker who climbs a block at a time can reach. */
public final class StepScan {
    public static void main(String[] a) {
        net.minecraft.SharedConstants.createGameVersion();
        net.minecraft.Bootstrap.initialize();
        PlaneField.salt = Long.parseLong(a[0]);
        PlaneField.relief = true;
        int x0 = Integer.parseInt(a[1]), z0 = Integer.parseInt(a[2]), n = Integer.parseInt(a[3]);
        int[] level = new int[n * n];
        boolean[] walk = new boolean[n * n];
        for (int z = 0; z < n; z++) {
            for (int x = 0; x < n; x++) {
                boolean stream = PlaneField.stream(x0 + x, z0 + z);
                final int wx = x0 + x, wz = z0 + z;
                boolean land = !stream && !PlaneField.islands(wx, wz, wx, wz).stream().noneMatch(i -> i.covers(wx, wz));
                walk[z * n + x] = stream || land;
                level[z * n + x] = stream || land ? PlaneField.level(x0 + x, z0 + z) : 0;
            }
        }
        int[] by = new int[6];
        int cells = 0;
        StringBuilder where = new StringBuilder();
        for (int z = 0; z < n; z++) {
            for (int x = 0; x < n; x++) {
                if (!walk[z * n + x]) {
                    continue;
                }
                cells++;
                for (int[] d : new int[][]{{1, 0}, {0, 1}}) {
                    int ax = x + d[0], az = z + d[1];
                    if (ax < n && az < n && walk[az * n + ax]) {
                        int step = Math.abs(level[az * n + ax] - level[z * n + x]);
                        by[Math.min(5, step)]++;
                        if (step >= 2 && where.length() < 600) {
                            where.append(' ').append(x0 + x).append(',').append(z0 + z).append(':').append(level[z * n + x]).append('>').append(level[az * n + ax]);
                        }
                    }
                }
            }
        }
        // what lies cut off: pieces of stream and island that touch no edge of the square looked at, so that nothing leads to them from outside it
        {
            int[] part = new int[n * n];
            int count = 0;
            StringBuilder cut = new StringBuilder();
            java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<>();
            for (int k = 0; k < n * n; k++) {
                if (!walk[k] || part[k] != 0) {
                    continue;
                }
                count++;
                int size = 0, streams = 0, sx = 0, sz = 0;
                boolean edge = false;
                part[k] = count;
                queue.add(k);
                while (!queue.isEmpty()) {
                    int at = queue.poll(), x = at % n, z = at / n;
                    size++;
                    sx += x;
                    sz += z;
                    streams += PlaneField.stream(x0 + x, z0 + z) ? 1 : 0;
                    edge |= x == 0 || z == 0 || x == n - 1 || z == n - 1;
                    for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                        int ax = x + d[0], az = z + d[1];
                        if (ax < 0 || az < 0 || ax >= n || az >= n) {
                            continue;
                        }
                        int to = az * n + ax;
                        if (walk[to] && part[to] == 0) {
                            part[to] = count;
                            queue.add(to);
                        }
                    }
                }
                if (!edge) {
                    cut.append(" [").append(size).append(" cells, ").append(streams).append(" of stream, about ").append(x0 + sx / size).append(',').append(z0 + sz / size)
                        .append(PlaneField.backwaterAt(x0 + sx / size + 0.5, z0 + sz / size + 0.5) != null ? ", a backwater" : "").append(']');
                }
            }
            System.out.println("cut off from every edge:" + (cut.length() == 0 ? " nothing" : cut.toString()));
        }
        // components: any step, and steps of a block at most
        int[] any = parts(n, walk, level, 99), one = parts(n, walk, level, 1);
        System.out.println("cells " + cells + " pairs by step 0.." + java.util.Arrays.toString(by) + " parts any " + any[0] + " (largest " + any[1] + ") by one " + one[0] + " (largest " + one[1] + ")" + where);
    }

    private static int[] parts(int n, boolean[] walk, int[] level, int most) {
        int[] part = new int[n * n];
        int count = 0, largest = 0;
        java.util.ArrayDeque<Integer> queue = new java.util.ArrayDeque<>();
        for (int k = 0; k < n * n; k++) {
            if (!walk[k] || part[k] != 0) {
                continue;
            }
            count++;
            int size = 0;
            part[k] = count;
            queue.add(k);
            while (!queue.isEmpty()) {
                int at = queue.poll(), x = at % n, z = at / n;
                size++;
                for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    int ax = x + d[0], az = z + d[1];
                    if (ax < 0 || az < 0 || ax >= n || az >= n) {
                        continue;
                    }
                    int to = az * n + ax;
                    if (walk[to] && part[to] == 0 && Math.abs(level[to] - level[at]) <= most) {
                        part[to] = count;
                        queue.add(to);
                    }
                }
            }
            largest = Math.max(largest, size);
        }
        return new int[]{count, largest};
    }
}
