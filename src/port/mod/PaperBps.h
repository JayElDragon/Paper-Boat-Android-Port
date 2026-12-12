#pragma once
#include <array>
#include <cstdint>
#include <cstring>
#include <string>
#include <vector>

namespace PaperBps {
inline uint32_t crc(const uint8_t* p, size_t size) {
    static const auto table = [] {
        std::array<uint32_t,256> t{};
        for (uint32_t i=0; i<256; ++i) {
            uint32_t x=i;
            for (int j=0;j<8;++j) x=(x>>1)^((x&1)?0xedb88320u:0u);
            t[i]=x;
        }
        return t;
    }();
    uint32_t c=~0u;
    while (size--) c=(c>>8)^table[(c^*p++)&255];
    return ~c;
}

inline bool apply(const std::vector<uint8_t>& src, const std::vector<uint8_t>& patch,
                  std::vector<uint8_t>& dst, std::string& error) {
    auto fail=[&](const char* msg){error=msg;return false;};
    if (patch.size()<19 || std::memcmp(patch.data(),"BPS1",4)) return fail("Invalid BPS patch.");
    const size_t end=patch.size()-12;
    auto word=[&](size_t i){
        return uint32_t(patch[i])|(uint32_t(patch[i+1])<<8)|(uint32_t(patch[i+2])<<16)|(uint32_t(patch[i+3])<<24);
    };
    if (crc(patch.data(),end+8)!=word(end+8)) return fail("BPS checksum mismatch.");
    size_t pos=4;
    auto read=[&](uint64_t& n){
        n=0;
        for(unsigned shift=0;shift<=28 && pos<end;shift+=7){
            uint8_t b=patch[pos++];
            n+=uint64_t(b&127)<<shift;
            if (b&128) return true;
            n+=uint64_t(128)<<shift;
        }
        return false;
    };
    uint64_t inSize,outSize,meta;
    if (!read(inSize)||!read(outSize)||!read(meta)||meta>end-pos||
        outSize<src.size()||outSize>64u*1024*1024) return fail("Unsupported BPS header.");
    if (inSize!=src.size()||crc(src.data(),src.size())!=word(end)) return fail("BPS needs the original USA ROM.");
    pos+=meta;
    dst.resize(outSize);
    size_t written=0;
    int64_t offsets[2]={};
    while (pos<end) {
        uint64_t action;
        if (!read(action)) return fail("Invalid BPS action.");
        const auto count=(action>>2)+1;
        if (count>outSize-written) return fail("BPS target overflow.");
        const int type=int(action&3);
        if (type==0) {
            if (written+count>src.size()) return fail("BPS read outside source.");
            std::memcpy(dst.data()+written,src.data()+written,count);
        } else if (type==1) {
            if (count>end-pos) return fail("Truncated BPS literals.");
            std::memcpy(dst.data()+written,patch.data()+pos,count);
            pos+=count;
        } else {
            uint64_t delta;
            if (!read(delta)) return fail("Invalid BPS offset.");
            auto& off=offsets[type-2];
            off+=(delta&1)?-int64_t(delta>>1):int64_t(delta>>1);
            if (off<0) return fail("Negative BPS offset.");
            if (type==2) {
                if (uint64_t(off)+count>src.size()) return fail("Invalid BPS source copy.");
                std::memcpy(dst.data()+written,src.data()+off,count);
            } else {
                if (uint64_t(off)>=written) return fail("Invalid BPS target copy.");
                // A target copy may reference earlier bytes in this same run.
                for (size_t j=0;j<count;++j) dst[written+j]=dst[off+j];
            }
            off+=int64_t(count);
        }
        written+=count;
    }
    if (written!=outSize||crc(dst.data(),dst.size())!=word(end+4)) return fail("BPS output checksum mismatch.");
    return true;
}
}
