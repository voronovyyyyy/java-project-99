package hexlet.code.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.openapitools.jackson.nullable.JsonNullable;

/**
 * Частичное изменение пользователя: отсутствующее поле сохраняет значение, явный null очищает
 * необязательные поля. Email и пароль проверяются также при передаче null.
 */
@Getter
@Setter
public class UserUpdateDTO {
    private JsonNullable<@NotBlank @Email String> email = JsonNullable.undefined();
    private JsonNullable<String> firstName = JsonNullable.undefined();
    private JsonNullable<String> lastName = JsonNullable.undefined();
    private JsonNullable<@NotBlank @Size(min = 3, max = 72) String> password =
            JsonNullable.undefined();
}
