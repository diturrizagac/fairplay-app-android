package com.iturrizaga.fairplay.core.network.config

import com.iturrizaga.fairplay.core.network.HttpTransport

interface ConfigAPI

class HttpConfigAPI(transport: HttpTransport) : ConfigAPI
