package service;

import java.io.IOException;

/**
 * 数据持久化服务接口。
 */
public interface DataPersistenceService {
    /**
     * 从文件加载数据到内存。
     */
    void loadData() throws IOException;

    /**
     * 将内存中的数据保存到文件。
     */
    void saveData() throws IOException;
}
