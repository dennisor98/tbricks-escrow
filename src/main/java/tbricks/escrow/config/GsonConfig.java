package tbricks.escrow.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GsonConfig {
    @Bean
    public Gson gson() {
        return new GsonBuilder()
                .setPrettyPrinting()        // 美化输出
                .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'") //for date serialization
                .serializeNulls()           // 保留 null 字段
//                .setDateFormat("yyyy-MM-dd HH:mm:ss") // 格式化日期
                .create();
    }
}

