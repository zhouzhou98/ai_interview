class QuestionDistributionDto:
    project: int
    mysql: int
    redis: int
    java_basic: int
    java_collection: int
    java_concurrent: int
    spring: int

    def __init__(
             self,
             project: int,
             mysql: int,
             redis: int,
             java_basic: int,
             java_collection: int,
             java_concurrent: int,
             spring: int
    ):
        self.project = project
        self.mysql = mysql
        self.redis = redis
        self.java_basic = java_basic
        self.java_collection = java_collection
        self.java_concurrent = java_concurrent
        self.spring = spring