:::mermaid
flowchart LR

    A[程式啟動] --> B[開始畫面]
    B --> C[玩家點擊開始]

    
    C --> D
    subgraph GamePlay[ ]
        direction TB
        D[遊戲進行中]
        E[創建方塊]
        F[更新方塊狀態 <br/>移動 / 旋轉 / 下落]
        G{是否觸頂?}

        D --> E
        E --> F
        F --> G
        G -- 否 --> E
    G -- 是 --> H[遊戲結束]
    end

    H --> I[更新最高分]
    I --> B
:::