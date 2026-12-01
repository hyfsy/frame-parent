// package io.github.hyfsy.frame.core.route.shadow.redis.connection.redisson;
//
// import io.github.hyfsy.frame.core.route.shadow.redis.RedisNodeInfo;
// import io.github.hyfsy.frame.core.route.shadow.redis.key.ShadowNode;
// import org.redisson.api.NatMapper;
// import org.redisson.misc.RedisURI;
//
// public class ShadowNatMapper implements NatMapper {
//
//     private final NatMapper natMapper;
//
//     public ShadowNatMapper(NatMapper natMapper) {
//         this.natMapper = natMapper;
//     }
//
//     @Override
//     public RedisURI map(RedisURI uri) {
//         RedisNodeInfo redisNodeInfo = new RedisNodeInfo()
//                 .setHost(uri.getHost())
//                 .setPort(uri.getPort());
//         redisNodeInfo = ShadowNode.shadow(redisNodeInfo); // to real
//         RedisURI realRedisURI = new RedisURI(uri.isSsl() ? "rediss" : "redis", redisNodeInfo.getHost(), redisNodeInfo.getPort());
//         RedisURI mappedRealRedisURI = natMapper.map(realRedisURI);
//         redisNodeInfo = new RedisNodeInfo()
//                 .setHost(mappedRealRedisURI.getHost())
//                 .setPort(mappedRealRedisURI.getPort());
//         redisNodeInfo = ShadowNode.shadow(redisNodeInfo); // to shadow
//         return new RedisURI(uri.isSsl() ? "rediss" : "redis", redisNodeInfo.getHost(), redisNodeInfo.getPort());
//     }
// }
