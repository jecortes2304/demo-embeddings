package com.cortestudios.demoembeddings.model.generic;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Pagination<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = 420895503492881770L;
    private List<T> content;
    private PageInfo pageInfo;
}
