package cn.edu.scau.mis;
import cn.edu.scau.mis.product.ProductRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
class ProductApiIntegrationTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json;
 @Test void categoryXmlMapperAndProductPaginationWork() throws Exception {
  mvc.perform(get("/api/categories")).andExpect(status().isOk()).andExpect(jsonPath("$.data",hasSize(2)));
  mvc.perform(get("/api/products").param("page","1").param("size","2").param("keyword","茶"))
    .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(1)).andExpect(jsonPath("$.data.records[0].itemId").value("P1003"));
 }
 @Test void createsProductAndUploadsMainImage() throws Exception {
  String body="{\"itemId\":\"T9001\",\"name\":\"测试杯\",\"categoryId\":1,\"price\":12.50,\"stock\":8}";
  String response=mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.data.id").isNumber()).andReturn().getResponse().getContentAsString();
  long id=json.readTree(response).path("data").path("id").asLong();
  MockMultipartFile image=new MockMultipartFile("file","cup.png","image/png",new byte[]{(byte)137,80,78,71,13,10,26,10});
  mvc.perform(multipart("/api/products/{id}/image",id).file(image)).andExpect(status().isOk()).andExpect(jsonPath("$.data.mainImageUrl",startsWith("/objects/")));
  mvc.perform(get("/api/products").param("keyword","测试杯")).andExpect(status().isOk()).andExpect(jsonPath("$.data.records[0].mainImageKey",not(emptyString())));
 }
 @Test void rejectsInvalidPaginationAndOversizedImages() throws Exception {
  mvc.perform(get("/api/products").param("page","0")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(400));
  mvc.perform(multipart("/api/products/{id}/image",1).file(new MockMultipartFile("file","bad.png","image/png",new byte[5*1024*1024+1])))
    .andExpect(status().isBadRequest());
 }
}
