package com.airp.service.biz.storage;

import com.airp.config.StorageConfig;
import io.minio.MinioClient;
import io.minio.ListObjectsArgs;
import io.minio.Result;
import io.minio.messages.Item;
import com.obs.services.ObsClient;
import com.obs.services.model.ListObjectsRequest;
import com.obs.services.model.ObjectListing;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * StorageCapacityService
 *
 * <p>统计对象存储容量（已用、总量、剩余、百分比）。</p>
 */
@Service
public class StorageCapacityService {

    @Resource
    private StorageConfig storageConfig;

    @Resource(name = "minioStorageService")
    private MinioStorageService minio;

    @Resource(name = "huaweiObsStorageService")
    private HuaweiObsStorageService obs;

    public Capacity getCapacity() {
        String type = storageConfig.getType();
        if ("minio".equalsIgnoreCase(type)) {
            return statMinio();
        }
        return statObs();
    }

    private Capacity statMinio() {
        try {
            StorageConfig.MinioConfig c = storageConfig.getMinio();
            MinioClient client = (MinioClient) MinioClient.builder()
                .endpoint(c.getEndpoint())
                .credentials(c.getAccessKey(), c.getSecretKey())
                .build();

            long used = 0L;
            Iterable<Result<Item>> results = client.listObjects(
                ListObjectsArgs.builder()
                    .bucket(c.getBucketName())
                    .recursive(true)
                    .build()
            );
            for (Result<Item> r : results) {
                Item item = r.get();
                if (!item.isDir()) {
                    used += item.size();
                }
            }
            Long total = c.getCapacityBytes();
            Long free = (total != null && total > 0) ? Math.max(0L, total - used) : null;
            Double percent = (total != null && total > 0) ? (used * 100.0 / total) : null;
            return new Capacity("minio", used, total, free, percent);
        } catch (Exception e) {
            return new Capacity("minio", 0L, null, null, null);
        }
    }

    private Capacity statObs() {
        try {
            StorageConfig.ObsConfig c = storageConfig.getObs();
            ObsClient client = new ObsClient(c.getAccessKeyId(), c.getSecretAccessKey(), c.getEndpoint());
            long used = 0L;
            String marker = null;
            do {
                ListObjectsRequest req = new ListObjectsRequest(c.getBucketName());
                req.setMarker(marker);
                req.setMaxKeys(1000);
                ObjectListing list = client.listObjects(req);
                for (com.obs.services.model.ObsObject obj : list.getObjects()) {
                    long size = 0L;
                    try {
                        if (obj.getMetadata() != null) {
                            size = obj.getMetadata().getContentLength();
                        }
                    } catch (Exception ignore) { }
                    used += size;
                }
                marker = list.getNextMarker();
                if (!list.isTruncated()) {
                    marker = null;
                }
            } while (marker != null);
            Long total = c.getCapacityBytes();
            Long free = (total != null && total > 0) ? Math.max(0L, total - used) : null;
            Double percent = (total != null && total > 0) ? (used * 100.0 / total) : null;
            return new Capacity("obs", used, total, free, percent);
        } catch (Exception e) {
            return new Capacity("obs", 0L, null, null, null);
        }
    }

    public static class Capacity {
        public final String type;
        public final long usedBytes;
        public final Long totalBytes;
        public final Long freeBytes;
        public final Double usedPercent;

        public Capacity(String type, long usedBytes, Long totalBytes, Long freeBytes, Double usedPercent) {
            this.type = type;
            this.usedBytes = usedBytes;
            this.totalBytes = totalBytes;
            this.freeBytes = freeBytes;
            this.usedPercent = usedPercent;
        }
    }
}


